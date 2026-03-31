package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class ConfidenceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confidence);

        String modality = getIntent().getStringExtra("modality");
        int patientId = getIntent().getIntExtra("PATIENT_ID", 1);
        int kvp = getIntent().getIntExtra("KVP", 120);
        int mas = getIntent().getIntExtra("MAS", 200);

        calculateAndDisplayConfidence(modality, kvp, mas);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(android.R.id.content).setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsComparisonActivity.class);
            intent.putExtra("modality", modality);
            intent.putExtra("PATIENT_ID", patientId);
            intent.putExtra("REGION", getIntent().getStringExtra("REGION"));
            intent.putExtra("KVP", kvp);
            intent.putExtra("MAS", mas);
            intent.putExtra("REDUCTION_PCT", getIntent().getIntExtra("REDUCTION_PCT", 32));
            intent.putExtra("SID", getIntent().getStringExtra("SID"));
            intent.putExtra("FILTRATION", getIntent().getDoubleExtra("FILTRATION", 2.5));
            startActivity(intent);
        });
    }

    private void calculateAndDisplayConfidence(String modality, int kvp, int mas) {
        int confidence = 94; // Base confidence
        
        if ("CT".equals(modality)) {
            // Optimal ranges for CT Chest: KVP (100-120), MAS (150-250)
            if (kvp < 100) confidence -= 5;
            else if (kvp > 120) confidence -= 2; // High energy is okay but higher dose
            
            if (mas < 150) confidence -= 4;
            else if (mas > 300) confidence -= 3;
        } else {
            // Optimal ranges for XRAY: KVP (70-90), MAS (5-20)
            if (kvp < 70) confidence -= 6;
            else if (kvp > 90) confidence -= 4;
            
            if (mas < 5) confidence -= 5;
            else if (mas > 25) confidence -= 3;
        }

        // Clamp values
        if (confidence > 98) confidence = 98;
        if (confidence < 65) confidence = 65;

        TextView tvPercent = findViewById(R.id.tvConfidencePercent);
        TextView tvStatus = findViewById(R.id.tvConfidenceStatus);

        tvPercent.setText(confidence + "%");

        String status;
        int color;
        if (confidence >= 90) {
            status = "High";
            color = R.color.primary_green;
        } else if (confidence >= 80) {
            status = "Moderate";
            color = R.color.onboarding_title; // Blueish
        } else {
            status = "Limited";
            color = android.R.color.holo_orange_dark;
        }

        tvStatus.setText(status);
        tvStatus.setTextColor(ContextCompat.getColor(this, color));
    }
}
