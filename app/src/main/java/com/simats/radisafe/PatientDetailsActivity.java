package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.simats.radisafe.api.HospitalSetupRequest;
import com.simats.radisafe.api.PatientDetailsRequest;
import com.simats.radisafe.api.PatientDetailsResponse;
import com.simats.radisafe.api.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PatientDetailsActivity extends AppCompatActivity {

    private String selectedGender = "Male";
    private TextView btnMale, btnFemale, btnOther;
    private TextView tvSelectedRegion;
    private String currentModality;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_details);

        // Get passed data
        currentModality = getIntent().getStringExtra("MODALITY");
        if (currentModality == null) currentModality = "CT Scan";

        String region = getIntent().getStringExtra("SELECTED_REGION");
        if (region == null) region = (currentModality.equals("CT Scan") ? "CT - Chest" : "X-Ray - Not Selected");

        // Initialize views
        tvSelectedRegion = findViewById(R.id.tvSelectedRegion);
        tvSelectedRegion.setText(region);

        btnMale = findViewById(R.id.btnMale);
        btnFemale = findViewById(R.id.btnFemale);
        btnOther = findViewById(R.id.btnOther);

        // Set initial gender selection
        updateGenderUI();

        // Gender click listeners
        btnMale.setOnClickListener(v -> {
            selectedGender = "Male";
            updateGenderUI();
        });

        btnFemale.setOnClickListener(v -> {
            selectedGender = "Female";
            updateGenderUI();
        });

        btnOther.setOnClickListener(v -> {
            selectedGender = "Other";
            updateGenderUI();
        });

        // Other buttons
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnChangeRegion).setOnClickListener(v -> {
            Intent intent = new Intent(PatientDetailsActivity.this, SelectRegionActivity.class);
            intent.putExtra("MODALITY", currentModality);
            startActivity(intent);
            finish(); // Finish this to replace it in the stack OR handle with onActivityResult
        });
        
        findViewById(R.id.btnNextStep).setOnClickListener(v -> {
            savePatientDetails();
        });

        // Handle system back
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }

    private void savePatientDetails() {
        EditText etName = findViewById(R.id.etPatientName);
        EditText etId = findViewById(R.id.etPatientId);
        EditText etAge = findViewById(R.id.etAge);
        EditText etWeight = findViewById(R.id.etWeight);
        EditText etSpecial = findViewById(R.id.etSpecialConsiderations);

        String name = etName.getText().toString();
        String patientId = etId.getText().toString();
        String ageStr = etAge.getText().toString();
        String weightStr = etWeight.getText().toString();
        String special = etSpecial.getText().toString();
        String region = tvSelectedRegion.getText().toString();

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter Patient Name", Toast.LENGTH_SHORT).show();
            return;
        }
        if (ageStr.isEmpty()) {
            Toast.makeText(this, "Please enter Patient Age", Toast.LENGTH_SHORT).show();
            return;
        }
        if (weightStr.isEmpty()) {
            Toast.makeText(this, "Please enter Patient Weight", Toast.LENGTH_SHORT).show();
            return;
        }

        int age = Integer.parseInt(ageStr);
        double weight = Double.parseDouble(weightStr);

        HospitalSetupRequest dummy; // Ensure DTOs are available
        PatientDetailsRequest request = new PatientDetailsRequest(name, patientId, age, weight, selectedGender, region, special);

        String token = UserManager.getInstance(this).getToken();
        if (token == null) {
            Toast.makeText(this, "Authentication required", Toast.LENGTH_SHORT).show();
            return;
        }

        findViewById(R.id.btnNextStep).setEnabled(false);
        RetrofitClient.getApiService()
                .savePatientDetails("Token " + token, request)
                .enqueue(new Callback<PatientDetailsResponse>() {
                    @Override
                    public void onResponse(Call<PatientDetailsResponse> call, Response<PatientDetailsResponse> response) {
                        findViewById(R.id.btnNextStep).setEnabled(true);
                        if (response.isSuccessful() && response.body() != null) {
                            String message = response.body().getMessage();
                            if (message == null || message.isEmpty()) message = "Patient details stored successfully";
                            Toast.makeText(PatientDetailsActivity.this, message, Toast.LENGTH_SHORT).show();

                            int patientId = 1; // Fallback
                            if (response.body().getPatient() != null) {
                                patientId = response.body().getPatient().getId();
                            }

                            Intent intent;
                            if (currentModality.equals("CT Scan")) {
                                intent = new Intent(PatientDetailsActivity.this, MachineDetailsActivity.class);
                            } else {
                                intent = new Intent(PatientDetailsActivity.this, XrayUnitDetailsActivity.class);
                            }
                            intent.putExtra("PATIENT_ID", patientId);
                            intent.putExtra("REGION", region);
                            startActivity(intent);
                        } else {
                            try {
                                String errorBody = response.errorBody().string();
                                Toast.makeText(PatientDetailsActivity.this, "Error: " + errorBody, Toast.LENGTH_LONG).show();
                            } catch (Exception e) {
                                Toast.makeText(PatientDetailsActivity.this, "Failed to store patient details", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<PatientDetailsResponse> call, Throwable t) {
                        findViewById(R.id.btnNextStep).setEnabled(true);
                        String errorMsg = t.getMessage();
                        if (errorMsg != null && errorMsg.contains("Backend error")) {
                            Toast.makeText(PatientDetailsActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(PatientDetailsActivity.this, "Network Error: Please check your internet or Ngrok tunnel", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void updateGenderUI() {
        // Reset all
        btnMale.setBackgroundResource(R.drawable.bg_gender_unselected);
        btnMale.setTextColor(ContextCompat.getColor(this, R.color.onboarding_title));
        
        btnFemale.setBackgroundResource(R.drawable.bg_gender_unselected);
        btnFemale.setTextColor(ContextCompat.getColor(this, R.color.onboarding_title));
        
        btnOther.setBackgroundResource(R.drawable.bg_gender_unselected);
        btnOther.setTextColor(ContextCompat.getColor(this, R.color.onboarding_title));

        // Highlight selected
        switch (selectedGender) {
            case "Male":
                btnMale.setBackgroundResource(R.drawable.bg_gender_selected);
                btnMale.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
                break;
            case "Female":
                btnFemale.setBackgroundResource(R.drawable.bg_gender_selected);
                btnFemale.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
                break;
            case "Other":
                btnOther.setBackgroundResource(R.drawable.bg_gender_selected);
                btnOther.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
                break;
        }
    }
}
