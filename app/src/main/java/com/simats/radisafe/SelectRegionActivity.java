package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
public class SelectRegionActivity extends AppCompatActivity {

    private String currentModality;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_region);

        currentModality = getIntent().getStringExtra("MODALITY");
        if (currentModality == null) currentModality = "CT Scan";

        TextView tvModalityName = findViewById(R.id.tvModalityName);
        tvModalityName.setText(currentModality);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> navigateToModalitySelection());

        // Initialize region cards
        View cardHead = findViewById(R.id.cardHead);
        View cardChest = findViewById(R.id.cardChest);
        View cardAbdomen = findViewById(R.id.cardAbdomen);
        View cardPelvis = findViewById(R.id.cardPelvis);
        View cardSpine = findViewById(R.id.cardSpine);
        View cardExtremity = findViewById(R.id.cardExtremity);

        // Set click listeners (navigating to Patient Details)
        cardHead.setOnClickListener(v -> startPatientDetails("Head"));
        cardChest.setOnClickListener(v -> startPatientDetails("Chest"));
        cardAbdomen.setOnClickListener(v -> startPatientDetails("Abdomen"));
        cardPelvis.setOnClickListener(v -> startPatientDetails("Pelvis"));
        cardSpine.setOnClickListener(v -> startPatientDetails("Spine"));
        cardExtremity.setOnClickListener(v -> startPatientDetails("Extremity"));

        // Handle system back gesture/button
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                navigateToModalitySelection();
            }
        });
    }

    private void navigateToModalitySelection() {
        Intent intent = new Intent(SelectRegionActivity.this, StartNewStudyActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(SelectRegionActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void startPatientDetails(String region) {
        Intent intent = new Intent(SelectRegionActivity.this, PatientDetailsActivity.class);
        intent.putExtra("MODALITY", currentModality);
        intent.putExtra("SELECTED_REGION", (currentModality.equals("CT Scan") ? "CT - " : "X-Ray - ") + region);
        startActivity(intent);
    }
}
