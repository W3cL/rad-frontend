package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.simats.radisafe.api.RadiSafeApiService;
import com.simats.radisafe.api.RetrofitClient;
import com.simats.radisafe.api.ApplyRecommendationRequest;
import com.simats.radisafe.api.ApplyRecommendationResponse;
import java.util.Locale;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ExpectedDoseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expected_dose);

        String modality = getIntent().getStringExtra("modality");
        int patientId = getIntent().getIntExtra("PATIENT_ID", 1);
        int reduction = getIntent().getIntExtra("REDUCTION_PCT", 32);

        setupUI(reduction);

        findViewById(R.id.btnConfirmScan).setOnClickListener(v -> {
            confirmScan(patientId, modality);
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void setupUI(int reduction) {
        TextView tvMsv = findViewById(R.id.tvMsvValue);
        TextView tvBadge = findViewById(R.id.tvDoseBadge);
        String modality = getIntent().getStringExtra("modality");

        double baseDose = 7.0; // CT Reference
        double threshold = 5.0;

        if (modality != null && (modality.equalsIgnoreCase("XRAY") || modality.equalsIgnoreCase("X-Ray"))) {
            baseDose = 0.15; // X-Ray Reference (e.g. Chest)
            threshold = 0.10;
        }

        double optimizedDose = baseDose * (1.0 - (reduction / 100.0));

        if ("XRAY".equals(modality) || "X-Ray".equals(modality)) {
            tvMsv.setText(String.format(Locale.US, "%.2f", optimizedDose));
        } else {
            tvMsv.setText(String.format(Locale.US, "%.1f", optimizedDose));
        }

        if (optimizedDose < threshold) {
            tvBadge.setText("Below Reference Level (" + String.format(Locale.US, "%.2f", threshold) + ")");
        } else {
            tvBadge.setText("Slightly Above Reference");
        }
    }

    private void confirmScan(int patientId, String modality) {
        String token = UserManager.getInstance(this).getToken();
        if (token == null || token.isEmpty()) {
            showDialogAndNavigate("Confirmed", "Scan confirmed locally.", patientId, modality);
            return;
        }

        ApplyRecommendationRequest request = new ApplyRecommendationRequest(patientId, modality != null ? modality : "CT");
        RadiSafeApiService apiService = RetrofitClient.getApiService();
        Call<ApplyRecommendationResponse> call = apiService.confirmScan("Token " + token, request);

        call.enqueue(new Callback<ApplyRecommendationResponse>() {
            @Override
            public void onResponse(Call<ApplyRecommendationResponse> call, Response<ApplyRecommendationResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    showDialogAndNavigate("Success", response.body().getMessage(), patientId, modality);
                } else {
                    showDialogAndNavigate("Confirmed", "Scan confirmed locally (Backend response: " + response.code() + ").", patientId, modality);
                }
            }

            @Override
            public void onFailure(Call<ApplyRecommendationResponse> call, Throwable t) {
                showDialogAndNavigate("Confirmed", "Scan confirmed offline.", patientId, modality);
            }
        });
    }

    private void showDialogAndNavigate(String title, String message, int patientId, String modality) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> navigateToConfidence(patientId, modality))
                .show();
    }

    private void navigateToConfidence(int patientId, String modality) {
        Intent intent = new Intent(this, ConfidenceActivity.class);
        intent.putExtra("modality", modality);
        intent.putExtra("PATIENT_ID", patientId);
        intent.putExtra("REGION", getIntent().getStringExtra("REGION"));
        intent.putExtra("KVP", getIntent().getIntExtra("KVP", 120));
        intent.putExtra("MAS", getIntent().getIntExtra("MAS", 200));
        intent.putExtra("REDUCTION_PCT", getIntent().getIntExtra("REDUCTION_PCT", 32));
        intent.putExtra("SID", getIntent().getStringExtra("SID"));
        intent.putExtra("FILTRATION", getIntent().getDoubleExtra("FILTRATION", 2.5));
        startActivity(intent);
    }
}
