package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class SettingsComparisonActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings_comparison);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        String modality = getIntent().getStringExtra("modality");
        int patientId = getIntent().getIntExtra("PATIENT_ID", 1);
        int kvp = getIntent().getIntExtra("KVP", 120);
        int mas = getIntent().getIntExtra("MAS", 180);
        int reduction = getIntent().getIntExtra("REDUCTION_PCT", 32);

        setupUI(modality, kvp, mas, reduction);

        findViewById(android.R.id.content).setOnClickListener(v -> {
            Intent intent = new Intent(this, OptimizationFinalSummaryActivity.class);
            intent.putExtra("modality", modality);
            intent.putExtra("PATIENT_ID", patientId);
            intent.putExtra("REGION", getIntent().getStringExtra("REGION"));
            intent.putExtra("KVP", kvp);
            intent.putExtra("MAS", mas);
            intent.putExtra("REDUCTION_PCT", reduction);
            startActivity(intent);
        });
    }

    private void setupUI(String modality, int kvp, int mas, int reduction) {
        TextView tvNewKvp = findViewById(R.id.tvNewKvp);
        TextView tvNewMas = findViewById(R.id.tvNewMas);
        TextView tvOrigKvp = findViewById(R.id.tvOrigKvp);
        TextView tvOrigMas = findViewById(R.id.tvOrigMas);
        
        TextView tvLabel = findViewById(R.id.tvParam3Label);
        TextView tvOrig = findViewById(R.id.tvParam3Orig);
        TextView tvNew = findViewById(R.id.tvParam3New);

        TextView tvCurrentDose = findViewById(R.id.tvCurrentDose);
        TextView tvOptimizedDose = findViewById(R.id.tvOptimizedDose);

        // Update with received values
        tvNewKvp.setText(String.valueOf(kvp));
        tvNewMas.setText(String.valueOf(mas));
        
        boolean isXRay = (modality != null && (modality.equalsIgnoreCase("XRAY") || modality.equalsIgnoreCase("X-Ray")));

        // Show original values based on modality
        int baseKvp = isXRay ? 100 : 130;
        int baseMas = isXRay ? 40 : 220;
        tvOrigKvp.setText(String.valueOf(baseKvp));
        tvOrigMas.setText(String.valueOf(baseMas));

        // Dose display (mSv) - Modality specific thresholds
        double baseDose = isXRay ? 0.15 : 7.0;
        double optimizedDose = baseDose * (1.0 - (reduction / 100.0));
        
        TextView tvOptimizedBar = findViewById(R.id.tvOptimizedBarDose);
        TextView tvOriginalBar = findViewById(R.id.tvOriginalBarDose);
        
        if (isXRay) {
            tvCurrentDose.setText(String.format(Locale.US, "%.2f", baseDose));
            tvOptimizedDose.setText(String.format(Locale.US, "%.2f", optimizedDose));
            if (tvOptimizedBar != null) tvOptimizedBar.setText(String.format(Locale.US, "%.2f mSv", optimizedDose));
            if (tvOriginalBar != null) tvOriginalBar.setText(String.format(Locale.US, "%.2f mSv", baseDose));
        } else {
            tvCurrentDose.setText(String.format(Locale.US, "%.1f", baseDose));
            tvOptimizedDose.setText(String.format(Locale.US, "%.1f", optimizedDose));
            if (tvOptimizedBar != null) tvOptimizedBar.setText(String.format(Locale.US, "%.1f mSv", optimizedDose));
            if (tvOriginalBar != null) tvOriginalBar.setText(String.format(Locale.US, "%.1f mSv", baseDose));
        }

        if (isXRay) {
            double currentFiltration = getIntent().getDoubleExtra("FILTRATION", 2.5);
            tvLabel.setText("Filtration");
            tvOrig.setText("1.5 mm");
            tvNew.setText(String.format(Locale.US, "%.1f mm", currentFiltration));
        } else {
            String pitchStr = getIntent().getStringExtra("PITCH");
            if (pitchStr == null) pitchStr = "1.0";
            tvLabel.setText("Pitch");
            tvOrig.setText("1.0");
            tvNew.setText(pitchStr);
        }
    }
}
