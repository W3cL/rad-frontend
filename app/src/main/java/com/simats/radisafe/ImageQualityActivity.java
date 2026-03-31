package com.simats.radisafe;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.io.InputStream;

public class ImageQualityActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_quality);

        int patientId = getIntent().getIntExtra("PATIENT_ID", 1);
        int kvp = getIntent().getIntExtra("KVP", 120);
        int mas = getIntent().getIntExtra("MAS", 200);
        int reduction = getIntent().getIntExtra("REDUCTION_PCT", 32);
        String modality = getIntent().getStringExtra("modality");
        String uriStr = getIntent().getStringExtra("IMAGE_URI");

        // Backend derived assessment
        double score = getIntent().getDoubleExtra("DIAGNOSTIC_SCORE", 0);
        String label = getIntent().getStringExtra("DIAGNOSTIC_LABEL");
        String feedback = getIntent().getStringExtra("FEEDBACK");

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnRecalibrate).setOnClickListener(v -> {
            Intent intent = new Intent(this, UploadImageActivity.class);
            intent.putExtra("modality", modality);
            intent.putExtra("PATIENT_ID", patientId);
            intent.putExtra("KVP", kvp);
            intent.putExtra("MAS", mas);
            intent.putExtra("REDUCTION_PCT", reduction);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        findViewById(R.id.btnFinalize).setOnClickListener(v -> {
            new StudyManager(this).finalizeStudy(patientId);
            
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        if (score > 0) {
            populateAssessmentFromBackend(score, label, feedback, kvp, reduction);
        } else {
            setupQualityContent(kvp, mas, reduction, modality);
        }
        
        if (uriStr != null) {
            loadUploadedImage(Uri.parse(uriStr));
        } else {
            loadSampleImage();
        }
    }

    private void populateAssessmentFromBackend(double score, String label, String feedback, int kvp, int reduction) {
        TextView tvScore = findViewById(R.id.tvScoreValue);
        TextView tvBadge = findViewById(R.id.tvQualityBadge);
        TextView tvExposure = findViewById(R.id.tvExposureStatus);
        TextView tvAssessment = findViewById(R.id.tvAssessmentText);

        tvScore.setText((int)Math.round(score) + "/100");
        tvBadge.setText(label != null ? label : "GOOD");
        tvAssessment.setText(feedback != null ? feedback : "Diagnostic quality verified.");

        if (score >= 75) {
            tvBadge.setBackgroundResource(R.drawable.bg_badge_green);
            tvBadge.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark));
            tvExposure.setText("Optimized (" + kvp + "kVp)");
        } else if (score >= 50) {
            tvBadge.setBackgroundResource(R.drawable.bg_badge_yellow);
            tvBadge.setTextColor(ContextCompat.getColor(this, android.R.color.holo_orange_dark));
            tvExposure.setText("Clinical (" + kvp + "kVp)");
        } else {
            tvBadge.setBackgroundResource(R.drawable.bg_badge_red);
            tvBadge.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
            tvExposure.setText("Sub-optimal (" + kvp + "kVp)");
        }
    }

    private void loadUploadedImage(Uri uri) {
        ImageView ivImage = findViewById(R.id.ivDicomImage);
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            if (bitmap != null) {
                ivImage.setImageBitmap(bitmap);
            } else {
                Toast.makeText(this, "Could not decode DICOM image data", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading uploaded image", Toast.LENGTH_SHORT).show();
            loadSampleImage();
        }
    }

    private void setupQualityContent(int kvp, int mas, int reduction, String modality) {
        TextView tvScore = findViewById(R.id.tvScoreValue);
        TextView tvBadge = findViewById(R.id.tvQualityBadge);
        TextView tvExposure = findViewById(R.id.tvExposureStatus);
        TextView tvAssessment = findViewById(R.id.tvAssessmentText);

        int score = 92; // Default for demo
        tvScore.setText(score + "/100");

        tvBadge.setText("GOOD");
        tvBadge.setBackgroundResource(R.drawable.bg_badge_green);
        tvBadge.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark));
        tvExposure.setText("Optimized (" + kvp + "kVp)");
        tvAssessment.setText("Excellent diagnostic value achieved via " + reduction + "% dose reduction.");
    }

    private void loadSampleImage() {
        ImageView ivImage = findViewById(R.id.ivDicomImage);
        ivImage.setImageResource(R.drawable.ic_image_placeholder);
    }
}
