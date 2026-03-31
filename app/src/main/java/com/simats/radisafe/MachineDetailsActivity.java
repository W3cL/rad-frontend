package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import androidx.appcompat.app.AlertDialog;
import android.widget.TextView;
import java.util.HashMap;
import java.util.Map;

import com.simats.radisafe.api.MachineDetailsRequest;
import com.simats.radisafe.api.RetrofitClient;
import com.simats.radisafe.api.UserResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.widget.EditText;

public class MachineDetailsActivity extends AppCompatActivity {

    private String selectedManufacturer = "GE Healthcare";
    private String selectedModel = "Revolution CT";
    private TextView tvManufacturer, tvModel, tvLastCalibration;
    private EditText etSerialNumber, etTubeAge, etDetector;
    private int patientId;

    private final String[] manufacturers = {"GE Healthcare", "Siemens Healthineers", "Philips", "Canon (Toshiba)"};
    private final Map<String, String[]> modelsMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_machine_details);

        // Initialize model data
        modelsMap.put("GE Healthcare", new String[]{"Revolution CT", "Discovery CT750 HD", "Optima CT660", "BrightSpeed"});
        modelsMap.put("Siemens Healthineers", new String[]{"SOMATOM Drive", "SOMATOM Force", "SOMATOM Definition Edge", "SOMATOM Go.Now"});
        modelsMap.put("Philips", new String[]{"IQon Spectral CT", "Brilliance ICT", "Incisive CT"});
        modelsMap.put("Canon (Toshiba)", new String[]{"Aquilion One", "Aquilion Prime", "Aquilion Lightning"});

        tvManufacturer = findViewById(R.id.tvManufacturer);
        tvModel = findViewById(R.id.tvModel);
        etSerialNumber = findViewById(R.id.etSerialNumber);
        etTubeAge = findViewById(R.id.etTubeAge);
        etDetector = findViewById(R.id.etDetector);

        // Get patient ID from intent
        patientId = getIntent().getIntExtra("PATIENT_ID", 1);

        tvLastCalibration = findViewById(R.id.tvLastCalibration);
        updateCalibrationStatus();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnConfirmMachine).setOnClickListener(v -> {
            saveMachineDetails();
        });

        findViewById(R.id.btnManufacturer).setOnClickListener(v -> showManufacturerDialog());
        findViewById(R.id.btnModel).setOnClickListener(v -> showModelDialog());

        // Handle system back gesture/button
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }

    private void saveMachineDetails() {
        String sn = etSerialNumber.getText().toString();
        String tubeAge = etTubeAge.getText().toString();
        String detector = etDetector.getText().toString();

        if (sn.isEmpty()) {
            Toast.makeText(this, "Please enter Serial Number", Toast.LENGTH_SHORT).show();
            return;
        }

        MachineDetailsRequest request = new MachineDetailsRequest(patientId, selectedManufacturer, selectedModel, "CT Scan", sn, tubeAge, detector);

        String token = UserManager.getInstance(this).getToken();
        if (token == null) {
            Toast.makeText(this, "Authentication required", Toast.LENGTH_SHORT).show();
            return;
        }

        findViewById(R.id.btnConfirmMachine).setEnabled(false);
        RetrofitClient.getApiService()
                .saveMachineDetails("Token " + token, request)
                .enqueue(new Callback<UserResponse>() {
                    @Override
                    public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                        findViewById(R.id.btnConfirmMachine).setEnabled(true);
                        if (response.isSuccessful() && response.body() != null) {
                            String message = response.body().getMessage();
                            if (message == null || message.isEmpty()) message = "Machine details stored successfully";
                            Toast.makeText(MachineDetailsActivity.this, message, Toast.LENGTH_SHORT).show();

                            Intent intent;
                            String modality = getIntent().getStringExtra("MODALITY");
                            String region = getIntent().getStringExtra("REGION");
                            
                            if ("X-Ray".equals(modality)) {
                                intent = new Intent(MachineDetailsActivity.this, XrayExposureSettingsActivity.class);
                            } else {
                                intent = new Intent(MachineDetailsActivity.this, ExposureSettingsActivity.class);
                            }
                            
                            intent.putExtra("PATIENT_ID", patientId);
                            intent.putExtra("REGION", region);
                            startActivity(intent);
                        } else {
                            try {
                                String errorBody = response.errorBody().string();
                                Toast.makeText(MachineDetailsActivity.this, "Error: " + errorBody, Toast.LENGTH_LONG).show();
                            } catch (Exception e) {
                                Toast.makeText(MachineDetailsActivity.this, "Failed to store machine details", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<UserResponse> call, Throwable t) {
                        findViewById(R.id.btnConfirmMachine).setEnabled(true);
                        String errorMsg = t.getMessage();
                        if (errorMsg != null && errorMsg.contains("Backend error")) {
                            Toast.makeText(MachineDetailsActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(MachineDetailsActivity.this, "Network Error: Please check your internet or Ngrok tunnel", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void showManufacturerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Manufacturer");
        builder.setItems(manufacturers, (dialog, which) -> {
            selectedManufacturer = manufacturers[which];
            tvManufacturer.setText(selectedManufacturer);
            
            // Reset model when manufacturer changes
            selectedModel = modelsMap.get(selectedManufacturer)[0];
            tvModel.setText(selectedModel);
        });
        builder.show();
    }

    private void showModelDialog() {
        String[] models = modelsMap.get(selectedManufacturer);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Model for " + selectedManufacturer);
        builder.setItems(models, (dialog, which) -> {
            selectedModel = models[which];
            tvModel.setText(selectedModel);
        });
        builder.show();
    }

    private void updateCalibrationStatus() {
        android.content.SharedPreferences prefs = getSharedPreferences("CalibrationPrefs", MODE_PRIVATE);
        boolean isValid = prefs.getBoolean("is_calibration_valid", false);
        String lastDate = prefs.getString("last_calibration_date", "None");

        if (isValid) {
            tvLastCalibration.setText("last calibration valid: " + lastDate);
        } else {
            tvLastCalibration.setText("Calibration required");
        }
    }
}
