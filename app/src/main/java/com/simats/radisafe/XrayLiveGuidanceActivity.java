package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.simats.radisafe.api.ApplyRecommendationRequest;
import com.simats.radisafe.api.ApplyRecommendationResponse;
import com.simats.radisafe.api.RadiSafeApiService;
import com.simats.radisafe.api.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class XrayLiveGuidanceActivity extends AppCompatActivity {

    private int patientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_xray_live_guidance);

        patientId = getIntent().getIntExtra("PATIENT_ID", 1);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnApply).setOnClickListener(v -> applyRecommendation());
    }

    private void applyRecommendation() {
        String token = UserManager.getInstance(this).getToken();
        if (token == null) {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_SHORT).show();
            return;
        }

        ApplyRecommendationRequest request = new ApplyRecommendationRequest(patientId, "XRAY");
        RadiSafeApiService apiService = RetrofitClient.getApiService();

        apiService.proceedToScan("Token " + token, request).enqueue(new Callback<ApplyRecommendationResponse>() {
            @Override
            public void onResponse(Call<ApplyRecommendationResponse> call, Response<ApplyRecommendationResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    new androidx.appcompat.app.AlertDialog.Builder(XrayLiveGuidanceActivity.this)
                        .setTitle("Success")
                        .setMessage(response.body().getMessage())
                        .setPositiveButton("Proceed", (dialog, which) -> {
                            Intent intent = new Intent(XrayLiveGuidanceActivity.this, ThresholdWarningActivity.class);
                            intent.putExtra("modality", "X-Ray");
                            intent.putExtra("PATIENT_ID", patientId);
                            intent.putExtra("REGION", getIntent().getStringExtra("REGION"));
                            intent.putExtra("KVP", getIntent().getIntExtra("KVP", 90));
                            intent.putExtra("MAS", getIntent().getIntExtra("MAS", 25));
                            intent.putExtra("REDUCTION_PCT", getIntent().getIntExtra("REDUCTION_PCT", 32));
                            intent.putExtra("SID", getIntent().getStringExtra("SID"));
                            intent.putExtra("FILTRATION", getIntent().getDoubleExtra("FILTRATION", 2.5));
                            startActivity(intent);
                        })
                        .setCancelable(false)
                        .show();
                } else {
                    String error = "Failed to apply recommendation";
                    if (response.errorBody() != null) {
                        try {
                            error = response.errorBody().string();
                        } catch (Exception e) {}
                    }
                    Toast.makeText(XrayLiveGuidanceActivity.this, error, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApplyRecommendationResponse> call, Throwable t) {
                String errorMsg = t.getMessage();
                if (errorMsg != null && errorMsg.contains("Backend error")) {
                    Toast.makeText(XrayLiveGuidanceActivity.this, "Backend error: Ngrok tunnel is invalid or expired.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(XrayLiveGuidanceActivity.this, "Network error: " + errorMsg, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
