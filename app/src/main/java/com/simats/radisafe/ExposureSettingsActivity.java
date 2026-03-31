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

public class ExposureSettingsActivity extends AppCompatActivity {

    private int currentMas = 200;
    private int currentKvp = 120;
    private TextView tvMasValue, tvKvpValue, tvRotationTime, tvSliceThickness;
    private EditText etPitch, etScanLength;
    private int patientId;

    private final String[] rotationTimeOptions = {"0.35s", "0.5s", "0.75s", "1.0s", "1.5s", "2.0s"};
    private final String[] sliceThicknessOptions = {"0.625 mm", "1.25 mm", "2.5 mm", "5.0 mm", "7.5 mm", "10.0 mm"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exposure_settings);

        // Initialize views
        tvMasValue = findViewById(R.id.tvMasValue);
        tvKvpValue = findViewById(R.id.tvKvpValue);
        tvRotationTime = findViewById(R.id.tvRotationTime);
        tvSliceThickness = findViewById(R.id.tvSliceThickness);
        etPitch = findViewById(R.id.etPitch);
        etScanLength = findViewById(R.id.etScanLength);

        patientId = getIntent().getIntExtra("PATIENT_ID", 1);

        // Tap-to-input logic for kVp
        findViewById(R.id.btnKvpEntry).setOnClickListener(v -> showKvpInputDialog());

        // Tap-to-input logic for mAs
        findViewById(R.id.btnMasEntry).setOnClickListener(v -> showMasInputDialog());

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
            Intent intent = new Intent(ExposureSettingsActivity.this, OptimizingDoseActivity.class);
            intent.putExtra("PATIENT_ID", patientId);
            intent.putExtra("REGION", getIntent().getStringExtra("REGION"));
            intent.putExtra("KVP", currentKvp);
            intent.putExtra("MAS", currentMas);
            intent.putExtra("ROTATION_TIME", tvRotationTime.getText().toString());
            intent.putExtra("SLICE_THICKNESS", tvSliceThickness.getText().toString());
            intent.putExtra("PITCH", etPitch.getText().toString());
            intent.putExtra("SCAN_LENGTH", etScanLength.getText().toString());
            intent.putExtra("modality", "CT");
            startActivity(intent);
        });

        findViewById(R.id.btnRotationTime).setOnClickListener(v -> showRotationTimeDialog());
        findViewById(R.id.btnSliceThickness).setOnClickListener(v -> showSliceThicknessDialog());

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

    private void showRotationTimeDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Select Rotation Time");
        builder.setItems(rotationTimeOptions, (dialog, which) -> {
            tvRotationTime.setText(rotationTimeOptions[which]);
        });
        builder.show();
    }

    private void showSliceThicknessDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Select Slice Thickness");
        builder.setItems(sliceThicknessOptions, (dialog, which) -> {
            tvSliceThickness.setText(sliceThicknessOptions[which]);
        });
        builder.show();
    }
}
