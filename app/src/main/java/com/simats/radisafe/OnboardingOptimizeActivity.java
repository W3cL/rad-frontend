package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class OnboardingOptimizeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding_optimize);

        // Highlight the first dot
        View dot1 = findViewById(R.id.dot1);
        if (dot1 != null) {
            dot1.setSelected(true);
        }

        Button btnGetStarted = findViewById(R.id.btnGetStarted);
        btnGetStarted.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(OnboardingOptimizeActivity.this, OnboardingActivity2.class);
                startActivity(intent);
                finish();
            }
        });
    }
}
