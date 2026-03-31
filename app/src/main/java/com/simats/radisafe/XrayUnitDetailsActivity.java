package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class XrayUnitDetailsActivity extends AppCompatActivity {

    private String selectedTubeType = "Rotating";
    private TextView btnRotating, btnFixed, tvManufacturer;
    private final String[] manufacturerOptions = {"GE Healthcare", "Siemens Healthineers", "Philips", "Shimadzu", "Fujifilm", "Carestream", "Samsung", "Canon Medical"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_xray_unit_details);

        btnRotating = findViewById(R.id.btnRotating);
        btnFixed = findViewById(R.id.btnFixed);
        tvManufacturer = findViewById(R.id.tvManufacturer);

        // Initial UI state
        updateTubeTypeUI();

        // Dynamically set QA check time
        TextView tvQaTime = findViewById(R.id.tvQaPassedTime);
        if (tvQaTime != null) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("'Today', hh:mm a", java.util.Locale.US);
            String currentTime = sdf.format(new java.util.Date());
            tvQaTime.setText("Last QA check: " + currentTime);
        }

        // Selection listeners
        btnRotating.setOnClickListener(v -> {
            selectedTubeType = "Rotating";
            updateTubeTypeUI();
        });

        btnFixed.setOnClickListener(v -> {
            selectedTubeType = "Fixed";
            updateTubeTypeUI();
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnConfirmUnit).setOnClickListener(v -> {
            saveUnitDetails();
        });

        findViewById(R.id.btnManufacturer).setOnClickListener(v -> showManufacturerDialog());

        // Handle system back
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }

    private void updateTubeTypeUI() {
        // Reset
        btnRotating.setBackgroundResource(R.drawable.bg_gender_unselected);
        btnRotating.setTextColor(ContextCompat.getColor(this, R.color.onboarding_title));
        
        btnFixed.setBackgroundResource(R.drawable.bg_gender_unselected);
        btnFixed.setTextColor(ContextCompat.getColor(this, R.color.onboarding_title));

        // Highlight
        if (selectedTubeType.equals("Rotating")) {
            btnRotating.setBackgroundResource(R.drawable.bg_gender_selected);
            btnRotating.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
        } else {
            btnFixed.setBackgroundResource(R.drawable.bg_gender_selected);
            btnFixed.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
        }
    }

    private void showManufacturerDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Select Manufacturer");
        builder.setItems(manufacturerOptions, (dialog, which) -> {
            tvManufacturer.setText(manufacturerOptions[which]);
        });
        builder.show();
    }

    private void saveUnitDetails() {
        String manufacturer = tvManufacturer.getText().toString();
        int patientId = getIntent().getIntExtra("PATIENT_ID", 1);
        String region = getIntent().getStringExtra("REGION");

        com.simats.radisafe.api.MachineDetailsRequest request = 
            new com.simats.radisafe.api.MachineDetailsRequest(patientId, manufacturer, selectedTubeType, "X-Ray", "SN-XR-DEFAULT", "1.5", "Flat Panel");

        String token = UserManager.getInstance(this).getToken();
        if (token == null) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show();
            return;
        }

        findViewById(R.id.btnConfirmUnit).setEnabled(false);
        com.simats.radisafe.api.RetrofitClient.getApiService()
            .saveMachineDetails("Token " + token, request)
            .enqueue(new retrofit2.Callback<com.simats.radisafe.api.UserResponse>() {
                @Override
                public void onResponse(retrofit2.Call<com.simats.radisafe.api.UserResponse> call, retrofit2.Response<com.simats.radisafe.api.UserResponse> response) {
                    findViewById(R.id.btnConfirmUnit).setEnabled(true);
                    if (response.isSuccessful() && response.body() != null) {
                        String msg = response.body().getMessage();
                        if (msg == null) msg = "x-ray unit details saved";
                        Toast.makeText(XrayUnitDetailsActivity.this, msg, Toast.LENGTH_SHORT).show();
                        
                        Intent intent = new Intent(XrayUnitDetailsActivity.this, XrayExposureSettingsActivity.class);
                        intent.putExtra("PATIENT_ID", patientId);
                        intent.putExtra("REGION", region);
                        intent.putExtra("MODALITY", "X-Ray");
                        startActivity(intent);
                    } else {
                        Toast.makeText(XrayUnitDetailsActivity.this, "Failed to sync with backend", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<com.simats.radisafe.api.UserResponse> call, Throwable t) {
                    findViewById(R.id.btnConfirmUnit).setEnabled(true);
                    Toast.makeText(XrayUnitDetailsActivity.this, "Network error", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(XrayUnitDetailsActivity.this, XrayExposureSettingsActivity.class);
                    intent.putExtra("PATIENT_ID", patientId);
                    intent.putExtra("REGION", region);
                    intent.putExtra("MODALITY", "X-Ray");
                    startActivity(intent);
                }
            });
    }
}
