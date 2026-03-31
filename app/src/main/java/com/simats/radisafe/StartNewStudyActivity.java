package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class StartNewStudyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start_new_study);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> navigateToDashboard());

        View cardCT = findViewById(R.id.cardCT);
        cardCT.setOnClickListener(v -> {
            Intent intent = new Intent(StartNewStudyActivity.this, SelectRegionActivity.class);
            intent.putExtra("MODALITY", "CT Scan");
            startActivity(intent);
        });

        View cardXR = findViewById(R.id.cardXR);
        cardXR.setOnClickListener(v -> {
            Intent intent = new Intent(StartNewStudyActivity.this, SelectRegionActivity.class);
            intent.putExtra("MODALITY", "X-Ray");
            startActivity(intent);
        });

        // Handle system back gesture/button using the modern OnBackPressedDispatcher
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                navigateToDashboard();
            }
        });
    }

    /**
     * Navigates back to the MainActivity (Dashboard) and clears the activity stack.
     */
    private void navigateToDashboard() {
        Intent intent = new Intent(StartNewStudyActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
