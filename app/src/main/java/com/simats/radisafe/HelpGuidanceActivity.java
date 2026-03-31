package com.simats.radisafe;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class HelpGuidanceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help_guidance);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Placeholder clicks for FAQ and other items
        android.view.View.OnClickListener placeholderListener = v -> 
            Toast.makeText(this, "Opening help topic...", Toast.LENGTH_SHORT).show();

        // FAQ Items
        // In a real app, these would navigate to detail screens
        findViewById(R.id.header).setOnClickListener(null); // Just to ensure we're not clicking the whole screen

        findViewById(R.id.btnGoToAbout).setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(this, AboutActivity.class);
            startActivity(intent);
        });

        Toast.makeText(this, "Welcome to Help & Guidance", Toast.LENGTH_SHORT).show();
    }
}
