package com.simats.radisafe;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class NotificationsActivity extends AppCompatActivity {

    private TextView tabAll, tabAlerts, tabUpdates;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        tabAll = findViewById(R.id.tabAll);
        tabAlerts = findViewById(R.id.tabAlerts);
        tabUpdates = findViewById(R.id.tabUpdates);

        findViewById(R.id.btnMarkAllRead).setOnClickListener(v -> {
            Toast.makeText(this, "Marked all as read", Toast.LENGTH_SHORT).show();
            // In a real app, this would update the data and UI
        });

        tabAll.setOnClickListener(v -> selectTab(tabAll));
        tabAlerts.setOnClickListener(v -> selectTab(tabAlerts));
        tabUpdates.setOnClickListener(v -> selectTab(tabUpdates));

        findViewById(R.id.btnGoToAudit).setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(this, AuditPrivacyActivity.class);
            startActivity(intent);
        });
    }

    private void selectTab(TextView selectedTab) {
        // Reset all tabs
        tabAll.setBackground(null);
        tabAll.setTextColor(getResources().getColor(android.R.color.darker_gray));
        
        tabAlerts.setBackground(null);
        tabAlerts.setTextColor(getResources().getColor(android.R.color.darker_gray));
        
        tabUpdates.setBackground(null);
        tabUpdates.setTextColor(getResources().getColor(android.R.color.darker_gray));

        // Highlight selected
        selectedTab.setBackgroundResource(R.drawable.bg_tab_container);
        selectedTab.setTextColor(getResources().getColor(android.R.color.white));
        
        Toast.makeText(this, "Showing " + selectedTab.getText(), Toast.LENGTH_SHORT).show();
    }
}
