package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class OnboardingActivity3 extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding_3);

        // Highlight the third dot
        View dot3 = findViewById(R.id.dot3);
        if (dot3 != null) {
            dot3.setSelected(true);
        }

        Button btnGetStarted = findViewById(R.id.btnGetStarted);
        btnGetStarted.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to Login after complete onboarding
                Intent intent = new Intent(OnboardingActivity3.this, LoginActivityHospital.class);
                startActivity(intent);
                finish();
            }
        });
    }
}
