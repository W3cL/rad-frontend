package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class OnboardingActivity2 extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding_2);

        // Highlight the second dot
        View dot2 = findViewById(R.id.dot2);
        if (dot2 != null) {
            dot2.setSelected(true);
        }

        Button btnNext = findViewById(R.id.btnNext);
        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(OnboardingActivity2.this, OnboardingActivity3.class);
                startActivity(intent);
                finish();
            }
        });
    }
}
