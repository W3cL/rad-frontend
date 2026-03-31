package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import java.util.Locale;

public class XrayExposureSettingsActivity extends AppCompatActivity {

    private int currentMas = 5;
    private int currentKvp = 110;
    private double currentFiltration = 2.5;
    private TextView tvMasValue, tvKvpValue, tvFiltrationValue;
    private int patientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_xray_exposure_settings);

        patientId = getIntent().getIntExtra("PATIENT_ID", 1);

        // Initialize views
        tvMasValue = findViewById(R.id.tvMasValue);
        tvKvpValue = findViewById(R.id.tvKvpValue);
        tvFiltrationValue = findViewById(R.id.tvFiltrationValue);

        // Tap-to-input logic for kVp
        findViewById(R.id.btnKvpEntry).setOnClickListener(v -> showKvpInputDialog());

        // Tap-to-input logic for mAs
        findViewById(R.id.btnMasEntry).setOnClickListener(v -> showMasInputDialog());

        // Tap-to-input logic for Filtration
        findViewById(R.id.btnFiltrationEntry).setOnClickListener(v -> showFiltrationInputDialog());

        // Grid Switch logic
        TextView tvGridStatus = findViewById(R.id.tvGridStatus);
        androidx.appcompat.widget.SwitchCompat switchGrid = findViewById(R.id.switchGrid);
        switchGrid.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                tvGridStatus.setText("On");
                tvGridStatus.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            } else {
                tvGridStatus.setText("Off");
                tvGridStatus.setTextColor(ContextCompat.getColor(this, R.color.onboarding_description));
            }
        });

        // AEC Switch logic
        TextView tvAecStatus = findViewById(R.id.tvAecStatus);
        androidx.appcompat.widget.SwitchCompat switchAec = findViewById(R.id.switchAec);
        switchAec.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                tvAecStatus.setText("On");
                tvAecStatus.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            } else {
                tvAecStatus.setText("Off");
                tvAecStatus.setTextColor(ContextCompat.getColor(this, R.color.onboarding_description));
            }
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnOptimize).setOnClickListener(v -> {
            String sid = "180"; // default value from UI

            Intent intent = new Intent(XrayExposureSettingsActivity.this, OptimizingDoseActivity.class);
            intent.putExtra("PATIENT_ID", patientId);
            intent.putExtra("KVP", currentKvp);
            intent.putExtra("MAS", currentMas);
            intent.putExtra("FILTRATION", currentFiltration);
            intent.putExtra("SID", sid);
            intent.putExtra("modality", "X-Ray");
            intent.putExtra("REGION", getIntent().getStringExtra("REGION"));
            startActivity(intent);
        });

        // Handle system back
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }

    private void showKvpInputDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter kVp Value");
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_manual_input, null);
        EditText input = view.findViewById(R.id.etValueInput);
        input.setText(String.valueOf(currentKvp));
        builder.setView(view);

        builder.setPositiveButton("Set", (dialog, which) -> {
            String valStr = input.getText().toString();
            if (!valStr.isEmpty()) {
                currentKvp = Integer.parseInt(valStr);
                tvKvpValue.setText(String.valueOf(currentKvp));
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showMasInputDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter mAs Value");
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_manual_input, null);
        EditText input = view.findViewById(R.id.etValueInput);
        input.setText(String.valueOf(currentMas));
        builder.setView(view);

        builder.setPositiveButton("Set", (dialog, which) -> {
            String valStr = input.getText().toString();
            if (!valStr.isEmpty()) {
                currentMas = Integer.parseInt(valStr);
                tvMasValue.setText(String.valueOf(currentMas));
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showFiltrationInputDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Filtration (mm Al)");
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_manual_input, null);
        EditText input = view.findViewById(R.id.etValueInput);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setText(String.valueOf(currentFiltration));
        builder.setView(view);

        builder.setPositiveButton("Set", (dialog, which) -> {
            String valStr = input.getText().toString();
            if (!valStr.isEmpty()) {
                currentFiltration = Double.parseDouble(valStr);
                tvFiltrationValue.setText(String.format(Locale.US, "%.1f", currentFiltration));
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}
