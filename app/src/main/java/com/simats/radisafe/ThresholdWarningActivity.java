package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.simats.radisafe.api.ApplyRecommendationRequest;
import com.simats.radisafe.api.ApplyRecommendationResponse;
import com.simats.radisafe.api.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ThresholdWarningActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_threshold_warning);

        String modality = getIntent().getStringExtra("modality");
        int patientId = getIntent().getIntExtra("PATIENT_ID", 1);
        int kvp = getIntent().getIntExtra("KVP", 120);

        setupUI(modality, kvp);

        findViewById(R.id.btnAdjust).setOnClickListener(v -> {
            Intent intent;
            if ("CT".equals(modality)) {
                intent = new Intent(ThresholdWarningActivity.this, ExposureSettingsActivity.class);
            } else {
                intent = new Intent(ThresholdWarningActivity.this, XrayExposureSettingsActivity.class);
            }
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btnProceed).setOnClickListener(v -> {
            String token = UserManager.getInstance(this).getToken();
            if (token == null || token.isEmpty()) {
                navigateToExpectedDose(modality, patientId);
                return;
            }

            ApplyRecommendationRequest request = new ApplyRecommendationRequest(patientId, modality != null ? modality : "CT");
            RetrofitClient.getApiService().proceedToScan("Token " + token, request)
                .enqueue(new Callback<ApplyRecommendationResponse>() {
                               @Override
                               public void onResponse(Call<ApplyRecommendationResponse> call, Response<ApplyRecommendationResponse> response) {
                                   if (response.isSuccessful() && response.body() != null) {
                                       new androidx.appcompat.app.AlertDialog.Builder(ThresholdWarningActivity.this)
                                               .setTitle("Status")
                                               .setMessage(response.body().getMessage())
                                               .setPositiveButton("Proceed", (dialog, which) -> {
                                                   navigateToExpectedDose(modality, patientId);
                                               })
                                               .setCancelable(false)
                                               .show();
                                   } else {
                                       navigateToExpectedDose(modality, patientId);
                                   }
                               }

                               @Override
                               public void onFailure(Call<ApplyRecommendationResponse> call, Throwable t) {
                                   navigateToExpectedDose(modality, patientId);
                               }
                });
        });
    }

    private void setupUI(String modality, int kvp) {
        TextView tvCurrentValue = findViewById(R.id.tvCurrentValue);
        TextView tvSafeLimit = findViewById(R.id.tvSafeLimit);
        TextView tvNote = findViewById(R.id.tvRecommendationNote);
        
        tvCurrentValue.setText("140");
        tvSafeLimit.setText("120"); 
        
        tvNote.setText("Recommendation:   Lower kVp to 120 and adjust mAs to compensate for image quality if necessary. High kVp increases scatter radiation.");
    }

    private void navigateToExpectedDose(String modality, int patientId) {
        Intent intent = new Intent(ThresholdWarningActivity.this, ExpectedDoseActivity.class);
        intent.putExtra("modality", modality);
        intent.putExtra("PATIENT_ID", patientId);
        intent.putExtra("REGION", getIntent().getStringExtra("REGION"));
        intent.putExtra("KVP", getIntent().getIntExtra("KVP", 120));
        intent.putExtra("MAS", getIntent().getIntExtra("MAS", 200));
        intent.putExtra("REDUCTION_PCT", getIntent().getIntExtra("REDUCTION_PCT", 32));
        intent.putExtra("SID", getIntent().getStringExtra("SID"));
        intent.putExtra("FILTRATION", getIntent().getDoubleExtra("FILTRATION", 2.5));
        startActivity(intent);
        finish();
    }
}
