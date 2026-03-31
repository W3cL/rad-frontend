package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.simats.radisafe.api.OptimizationRequest;
import com.simats.radisafe.api.OptimizationResponse;
import com.simats.radisafe.api.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.widget.Toast;
import com.simats.radisafe.UserManager;

public class OptimizingDoseActivity extends AppCompatActivity {

    private ImageView iconStep1, iconStep2, iconStep3;
    private TextView textStep1, textStep2, textStep3;
    private ProgressBar progressStep3;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_optimizing_dose);

        // Initialize UI elements
        iconStep1 = findViewById(R.id.iconStep1);
        iconStep2 = findViewById(R.id.iconStep2);
        iconStep3 = findViewById(R.id.iconStep3);
        textStep1 = findViewById(R.id.textStep1);
        textStep2 = findViewById(R.id.textStep2);
        textStep3 = findViewById(R.id.textStep3);
        progressStep3 = findViewById(R.id.progressStep3);

        // Start the optimization process
        performOptimization();
    }

    private void performOptimization() {
        resetSteps();

        // Animation stage 1
        handler.postDelayed(() -> completeStep(iconStep1, textStep1), 1000);

        // Animation stage 2
        handler.postDelayed(() -> completeStep(iconStep2, textStep2), 2000);

        // Final stage: API Call
        handler.postDelayed(this::callOptimizeApi, 3000);
    }

    private void callOptimizeApi() {
        int patientId = getIntent().getIntExtra("PATIENT_ID", 1);
        int kvp = getIntent().getIntExtra("KVP", 120);
        int mas = getIntent().getIntExtra("MAS", 200);
        String rotationTime = getIntent().getStringExtra("ROTATION_TIME");
        if (rotationTime == null) rotationTime = "0.5s";
        String sliceThickness = getIntent().getStringExtra("SLICE_THICKNESS");
        if (sliceThickness == null) sliceThickness = "0.625mm";
        String pitch = getIntent().getStringExtra("PITCH");
        if (pitch == null) pitch = "1.0";
        String scanLength = getIntent().getStringExtra("SCAN_LENGTH");
        if (scanLength == null) scanLength = "400mm";
        final int finalPatientId = patientId;
        final int finalKvp = kvp;
        final int finalMas = mas;
        final String finalModality = (getIntent().getStringExtra("modality") != null) ? getIntent().getStringExtra("modality") : "CT";
        final String finalRegion = getIntent().getStringExtra("REGION");
        final String finalPitch = (getIntent().getStringExtra("PITCH") != null) ? getIntent().getStringExtra("PITCH") : "1.0";
        final String finalSid = (getIntent().getStringExtra("SID") != null) ? getIntent().getStringExtra("SID") : "100";
        final double finalFiltration = getIntent().getDoubleExtra("FILTRATION", 2.5);

        OptimizationRequest request = new OptimizationRequest(
                finalPatientId, finalKvp, finalMas, finalModality, rotationTime, sliceThickness, finalPitch, scanLength, 0.45, "Optimization pending"
        );

        String token = UserManager.getInstance(this).getToken();
        if (token == null) {
            Toast.makeText(this, "Session expired, please login again", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        RetrofitClient.getApiService().optimizeDose("Token " + token, request).enqueue(new Callback<OptimizationResponse>() {
            @Override
            public void onResponse(Call<OptimizationResponse> call, Response<OptimizationResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(OptimizingDoseActivity.this, response.body().getMessage(), Toast.LENGTH_LONG).show();
                    
                    // Update UI to success
                    progressStep3.setVisibility(View.GONE);
                    iconStep3.setVisibility(View.VISIBLE);
                    completeStep(iconStep3, textStep3);
                    textStep3.setText("Dose Optimized Successfully");
                    textStep3.setTextColor(ContextCompat.getColor(OptimizingDoseActivity.this, R.color.primary_green));

                    // Save calibration status
                    saveCalibrationStatus();

                    // Navigate after a short delay
                    handler.postDelayed(() -> {
                        Intent intent = new Intent(OptimizingDoseActivity.this, OptimizationCompleteActivity.class);
                        intent.putExtra("modality", finalModality);
                        intent.putExtra("PATIENT_ID", finalPatientId);
                        intent.putExtra("REGION", finalRegion);
                        intent.putExtra("KVP", finalKvp);
                        intent.putExtra("MAS", finalMas);
                        intent.putExtra("PITCH", finalPitch);
                        intent.putExtra("SID", finalSid);
                        intent.putExtra("FILTRATION", finalFiltration);
                        startActivity(intent);
                        finish();
                    }, 1500);
                } else {
                    Toast.makeText(OptimizingDoseActivity.this, "Optimization failed on server", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onFailure(Call<OptimizationResponse> call, Throwable t) {
                String errorMsg = t.getMessage();
                if (errorMsg != null && errorMsg.contains("Backend error")) {
                    Toast.makeText(OptimizingDoseActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(OptimizingDoseActivity.this, "Network error during optimization", Toast.LENGTH_SHORT).show();
                }
                finish();
            }
        });
    }

    private void resetSteps() {
        iconStep1.setImageResource(R.drawable.ic_check_circle);
        iconStep1.setColorFilter(ContextCompat.getColor(this, R.color.dot_inactive));
        iconStep2.setImageResource(R.drawable.ic_check_circle);
        iconStep2.setColorFilter(ContextCompat.getColor(this, R.color.dot_inactive));
        iconStep3.setVisibility(View.GONE);
        progressStep3.setVisibility(View.VISIBLE);
    }

    private void completeStep(ImageView icon, TextView text) {
        icon.setImageResource(R.drawable.ic_check_circle_green);
        icon.setColorFilter(null); // Remove filter to show green
        text.setTextColor(ContextCompat.getColor(this, R.color.onboarding_title));
    }

    private void saveCalibrationStatus() {
        android.content.SharedPreferences prefs = getSharedPreferences("CalibrationPrefs", MODE_PRIVATE);
        android.content.SharedPreferences.Editor editor = prefs.edit();
        
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault());
        String currentDate = sdf.format(new java.util.Date());
        
        editor.putBoolean("is_calibration_valid", true);
        editor.putString("last_calibration_date", currentDate);
        editor.apply();
    }
}
