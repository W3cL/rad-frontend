package com.simats.radisafe;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class PerformanceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_performance);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}
