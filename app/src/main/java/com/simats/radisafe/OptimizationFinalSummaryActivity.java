package com.simats.radisafe;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.simats.radisafe.api.ApplyRecommendationRequest;
import com.simats.radisafe.api.ApplyRecommendationResponse;
import com.simats.radisafe.api.RetrofitClient;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OptimizationFinalSummaryActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_optimization_final_summary);

        String modality = getIntent().getStringExtra("modality");
        int patientId = getIntent().getIntExtra("PATIENT_ID", 1);
        int reduction = getIntent().getIntExtra("REDUCTION_PCT", 32);
        int kvp = getIntent().getIntExtra("KVP", 120);
        int mas = getIntent().getIntExtra("MAS", 200);

        setupUI(reduction);

        findViewById(R.id.btnStartScan).setOnClickListener(v -> {
            startScanInBackend(patientId, modality, kvp, mas, reduction);
        });

        findViewById(R.id.btnSave).setOnClickListener(v -> {
            if (checkPermissions()) {
                saveAsPdf();
            } else {
                requestPermissions();
            }
        });
    }

    private void startScanInBackend(int patientId, String modality, int kvp, int mas, int reduction) {
        String token = UserManager.getInstance(this).getToken();
        if (token == null) {
            proceedToNextScreen(patientId, modality, kvp, mas, reduction);
            return;
        }

        ApplyRecommendationRequest request = new ApplyRecommendationRequest(patientId, modality != null ? modality : "CT");
        RetrofitClient.getApiService().startScan("Token " + token, request).enqueue(new Callback<ApplyRecommendationResponse>() {
            @Override
            public void onResponse(Call<ApplyRecommendationResponse> call, Response<ApplyRecommendationResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(OptimizationFinalSummaryActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    proceedToNextScreen(patientId, modality, kvp, mas, reduction);
                } else {
                    proceedToNextScreen(patientId, modality, kvp, mas, reduction);
                }
            }

            @Override
            public void onFailure(Call<ApplyRecommendationResponse> call, Throwable t) {
                proceedToNextScreen(patientId, modality, kvp, mas, reduction);
            }
        });
    }

    private void proceedToNextScreen(int patientId, String modality, int kvp, int mas, int reduction) {
        String region = getIntent().getStringExtra("REGION");
        if (region == null) region = "Chest";
        
        boolean isXRay = (modality != null && (modality.equalsIgnoreCase("XRAY") || modality.equalsIgnoreCase("X-Ray")));
        double baseDose = isXRay ? 0.15 : 7.0;
        double msv = baseDose * (1.0 - (reduction / 100.0));

        // Save to local history
        StudyManager.PatientStudy study = new StudyManager.PatientStudy(patientId, modality, region, kvp, mas, reduction, msv, "CALIBRATED");
        new StudyManager(this).saveStudy(study);

        Intent intent = new Intent(this, UploadImageActivity.class);
        intent.putExtra("modality", modality);
        intent.putExtra("PATIENT_ID", patientId);
        intent.putExtra("REGION", region);
        intent.putExtra("KVP", kvp);
        intent.putExtra("MAS", mas);
        intent.putExtra("REDUCTION_PCT", reduction);
        intent.putExtra("MSV", msv);
        startActivity(intent);
        finish();
    }

    private void setupUI(int reduction) {
        TextView tvReductionTitle = findViewById(R.id.tvReductionTitle);
        TextView tvBeforeDose = findViewById(R.id.tvBeforeDose);
        TextView tvAfterDose = findViewById(R.id.tvAfterDose);

        tvReductionTitle.setText(reduction + "% Reduction");

        String modality = getIntent().getStringExtra("modality");
        boolean isXRay = (modality != null && (modality.equalsIgnoreCase("XRAY") || modality.equalsIgnoreCase("X-Ray")));
        double baseDose = isXRay ? 0.15 : 7.0;
        double optimizedDose = baseDose * (1.0 - (reduction / 100.0));

        if (isXRay) {
            tvBeforeDose.setText(String.format(Locale.US, "%.2f mSv", baseDose));
            tvAfterDose.setText(String.format(Locale.US, "%.2f mSv", optimizedDose));
        } else {
            tvBeforeDose.setText(String.format(Locale.US, "%.1f mSv", baseDose));
            tvAfterDose.setText(String.format(Locale.US, "%.1f mSv", optimizedDose));
        }
    }

    private boolean checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return true;
        }
        return ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermissions() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                saveAsPdf();
            } else {
                Toast.makeText(this, "Permission required to save PDF", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveAsPdf() {
        View view = getWindow().getDecorView().findViewById(android.R.id.content);
        if (view.getWidth() == 0 || view.getHeight() == 0) {
            Toast.makeText(this, "Error: View not ready", Toast.LENGTH_SHORT).show();
            return;
        }

        PdfDocument document = new PdfDocument();
        Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        view.draw(canvas);

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(view.getWidth(), view.getHeight(), 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        page.getCanvas().drawBitmap(bitmap, 0, 0, null);
        document.finishPage(page);

        String fileName = "RadiSafe_Summary_" + System.currentTimeMillis() + ".pdf";
        OutputStream outputStream = null;

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
                contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
                if (uri != null) {
                    outputStream = getContentResolver().openOutputStream(uri);
                }
            } else {
                File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!dir.exists()) dir.mkdirs();
                File file = new File(dir, fileName);
                outputStream = new FileOutputStream(file);
            }

            if (outputStream != null) {
                document.writeTo(outputStream);
                Toast.makeText(this, "PDF saved to Downloads folder", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        } finally {
            document.close();
            if (outputStream != null) {
                try {
                    outputStream.close();
                } catch (IOException ignored) {}
            }
        }
    }
}
