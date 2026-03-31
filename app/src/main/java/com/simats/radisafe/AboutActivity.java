package com.simats.radisafe;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Legal link placeholders
        findViewById(R.id.btnTOS).setOnClickListener(v -> 
            Toast.makeText(this, "Opening Terms of Service...", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.btnPrivacy).setOnClickListener(v -> 
            Toast.makeText(this, "Opening Privacy Policy...", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.btnLicenses).setOnClickListener(v -> 
            Toast.makeText(this, "Opening Open Source Licenses...", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.btnResearch).setOnClickListener(v -> 
            Toast.makeText(this, "Opening Research Paper PDF...", Toast.LENGTH_SHORT).show()
        );
    }
}
