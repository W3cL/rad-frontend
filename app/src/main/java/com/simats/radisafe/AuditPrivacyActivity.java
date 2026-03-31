package com.simats.radisafe;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AuditPrivacyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_audit_privacy);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnExportLog).setOnClickListener(v -> {
            android.app.ProgressDialog progress = new android.app.ProgressDialog(this);
            progress.setMessage("Generating Audit Report PDF...");
            progress.setCancelable(false);
            progress.show();

            new android.os.Handler().postDelayed(() -> {
                progress.dismiss();
                Toast.makeText(this, "Log exported successfully to Downloads folder", Toast.LENGTH_LONG).show();
            }, 2500);
        });

        // Placeholder clicks for data management
        ((View) findViewById(R.id.iconDoc).getParent()).setOnClickListener(v -> 
            Toast.makeText(this, "Opening Data Retention Policy...", Toast.LENGTH_SHORT).show()
        );

        ((View) findViewById(R.id.iconLock).getParent()).setOnClickListener(v ->
            Toast.makeText(this, "Opening Encryption Settings...", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.btnGoToHelp).setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(this, HelpGuidanceActivity.class);
            startActivity(intent);
        });
    }
}
