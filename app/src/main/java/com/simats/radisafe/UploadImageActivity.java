package com.simats.radisafe;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.simats.radisafe.api.ImageUploadResponse;
import com.simats.radisafe.api.RetrofitClient;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UploadImageActivity extends AppCompatActivity {

    private Uri selectedImageUri = null;
    private int patientId;
    private String modality;
    private int kvp, mas, reduction;
    private String region, pitch;

    private final ActivityResultLauncher<String> filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    Toast.makeText(this, "DICOM File selected: " + uri.getLastPathSegment(), Toast.LENGTH_SHORT).show();
                    findViewById(R.id.statusDot).setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                            getResources().getColor(android.R.color.holo_green_dark)));
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_image);

        // Parameters passed from summary
        patientId = getIntent().getIntExtra("PATIENT_ID", 1);
        modality = getIntent().getStringExtra("modality");
        kvp = getIntent().getIntExtra("KVP", 120);
        mas = getIntent().getIntExtra("MAS", 200);
        reduction = getIntent().getIntExtra("REDUCTION_PCT", 32);
        region = getIntent().getStringExtra("REGION");
        pitch = getIntent().getStringExtra("PITCH");
        if (pitch == null) pitch = "1.0";

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnBrowse).setOnClickListener(v -> {
            filePickerLauncher.launch("image/*");
        });

        findViewById(R.id.btnImportPACS).setOnClickListener(v -> {
            if (selectedImageUri == null) {
                Toast.makeText(this, "Please browse and select a DICOM image first", Toast.LENGTH_SHORT).show();
                return;
            }
            performMultipartUpload();
        });

        loadRecentUploads();
    }

    private void performMultipartUpload() {
        String token = UserManager.getInstance(this).getToken();
        if (token == null) {
            // Mock navigation for offline
            navigateStraight();
            return;
        }

        try {
            File file = getFileFromUri(selectedImageUri);
            RequestBody requestFile = RequestBody.create(MediaType.parse(getContentResolver().getType(selectedImageUri)), file);
            MultipartBody.Part body = MultipartBody.Part.createFormData("image", file.getName(), requestFile);

            RequestBody pIdBody = RequestBody.create(MultipartBody.FORM, String.valueOf(patientId));
            RequestBody regionBody = RequestBody.create(MultipartBody.FORM, region != null ? region : "Chest");
            RequestBody kvpBody = RequestBody.create(MultipartBody.FORM, String.valueOf(kvp));
            RequestBody masBody = RequestBody.create(MultipartBody.FORM, String.valueOf(mas));
            RequestBody pitchBody = RequestBody.create(MultipartBody.FORM, pitch);

            Call<ImageUploadResponse> call;
            if (modality != null && (modality.equalsIgnoreCase("X-Ray") || modality.equalsIgnoreCase("XRAY"))) {
                call = RetrofitClient.getApiService().processXray("Token " + token, pIdBody, regionBody, kvpBody, masBody, body);
            } else {
                call = RetrofitClient.getApiService().uploadImage("Token " + token, pIdBody, regionBody, kvpBody, masBody, pitchBody, body);
            }

            Toast.makeText(this, "📤 Uploading & Validating scan...", Toast.LENGTH_SHORT).show();
            findViewById(R.id.btnImportPACS).setEnabled(false);

            call.enqueue(new Callback<ImageUploadResponse>() {
                @Override
                public void onResponse(Call<ImageUploadResponse> call, Response<ImageUploadResponse> response) {
                    findViewById(R.id.btnImportPACS).setEnabled(true);
                    if (response.isSuccessful() && response.body() != null) {
                        ImageUploadResponse data = response.body();
                        Intent intent = new Intent(UploadImageActivity.this, ImageQualityActivity.class);
                        intent.putExtra("PATIENT_ID", patientId);
                        intent.putExtra("modality", modality);
                        intent.putExtra("KVP", kvp);
                        intent.putExtra("MAS", mas);
                        intent.putExtra("REDUCTION_PCT", reduction);
                        intent.putExtra("IMAGE_URI", selectedImageUri.toString());
                        intent.putExtra("DIAGNOSTIC_SCORE", data.getDiagnosticScore());
                        intent.putExtra("DIAGNOSTIC_LABEL", data.getDiagnosticLabel());
                        intent.putExtra("FEEDBACK", data.getFeedback());
                        intent.putExtra("PACS_STATUS", data.getPacsStatus());
                        startActivity(intent);
                    } else {
                        Toast.makeText(UploadImageActivity.this, "❌ Clinical Safety Rejection: Scan region mismatch or insufficient quality.", Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<ImageUploadResponse> call, Throwable t) {
                    findViewById(R.id.btnImportPACS).setEnabled(true);
                    Toast.makeText(UploadImageActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    // Fallback for demo
                    navigateStraight();
                }
            });

        } catch (Exception e) {
            Toast.makeText(this, "Error preparing file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateStraight() {
        Intent intent = new Intent(this, ImageQualityActivity.class);
        intent.putExtra("PATIENT_ID", patientId);
        intent.putExtra("modality", modality);
        intent.putExtra("KVP", kvp);
        intent.putExtra("MAS", mas);
        intent.putExtra("REDUCTION_PCT", reduction);
        intent.putExtra("IMAGE_URI", selectedImageUri.toString());
        startActivity(intent);
    }

    private File getFileFromUri(Uri uri) throws Exception {
        InputStream is = getContentResolver().openInputStream(uri);
        File tempFile = File.createTempFile("upload", ".dicom", getCacheDir());
        FileOutputStream fos = new FileOutputStream(tempFile);
        byte[] buffer = new byte[1024];
        int read;
        while ((read = is.read(buffer)) != -1) {
            fos.write(buffer, 0, read);
        }
        fos.flush();
        fos.close();
        is.close();
        return tempFile;
    }

    private void loadRecentUploads() {
        LinearLayout container = findViewById(R.id.recentUploadsContainer);
        container.removeAllViews();

        List<StudyManager.PatientStudy> studies = new StudyManager(this).getStudies();
        for (StudyManager.PatientStudy study : studies) {
            if (study.status.equals("CALIBRATED")) {
                View itemView = getLayoutInflater().inflate(R.layout.item_recent_study_entry, container, false);
                ((TextView)itemView.findViewById(R.id.tvStudyName)).setText(study.modality + " (P-" + study.patientId + ")");
                ((TextView)itemView.findViewById(R.id.tvStudyDetails)).setText(study.kvp + "kVp • " + study.mas + "mAs • " + study.reduction + "% Reduction");
                container.addView(itemView);
            }
        }
    }
}
