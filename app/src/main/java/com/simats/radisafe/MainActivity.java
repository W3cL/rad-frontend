package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        updateDashboardName();

        LinearLayout btnNewStudy = findViewById(R.id.btnNewStudy);
        btnNewStudy.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, StartNewStudyActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnSettings).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnAnalytics).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, TrendAnalysisActivity.class);
            startActivity(intent);
        });
            
        findViewById(R.id.btnAlerts).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AlertsActivity.class);
            startActivity(intent);
        });
            
        findViewById(R.id.btnReports).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, GenerateReportActivity.class);
            startActivity(intent);
        });
    }

    private void updateDashboardName() {
        String name = UserManager.getInstance(this).getName();
        ((TextView)findViewById(R.id.tvDashboardName)).setText("Dr. " + name);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDashboardName();
        loadRecentStudies();
    }

    private void loadRecentStudies() {
        LinearLayout container = findViewById(R.id.recentStudiesContainer);
        if (container == null) return;
        
        container.removeAllViews();

        List<StudyManager.PatientStudy> studies = new StudyManager(this).getStudies();
        int completedCount = 0;
        for (StudyManager.PatientStudy study : studies) {
            // ONLY show completed/finalized studies on the dashboard
            if ("COMPLETED".equals(study.status)) {
                completedCount++;
                View itemView = getLayoutInflater().inflate(R.layout.item_recent_study_entry, container, false);
                
                String title = (study.region != null ? study.region : study.modality) + " Optimization";
                ((TextView)itemView.findViewById(R.id.tvStudyName)).setText(title);
                
                boolean isXRay = (study.modality != null && (study.modality.equalsIgnoreCase("XRAY") || study.modality.equalsIgnoreCase("X-Ray")));
                String msvFormatted = isXRay ? String.format(java.util.Locale.US, "%.2f", study.msv) 
                                             : String.format(java.util.Locale.US, "%.1f", study.msv);

                String details = String.format(java.util.Locale.US, "Patient: P-%d • %d kVp • %d mAs • %s mSv", 
                    study.patientId, study.kvp, study.mas, msvFormatted);
                ((TextView)itemView.findViewById(R.id.tvStudyDetails)).setText(details);
                
                TextView tvStatus = itemView.findViewById(R.id.tvStudyStatus);
                tvStatus.setText("Finalized");
                tvStatus.setBackgroundResource(R.drawable.bg_badge_optimized);
                tvStatus.setTextColor(android.graphics.Color.parseColor("#10B981"));
                
                container.addView(itemView);
            }
        }
        
        // Update Studies Today count
        TextView tvStudiesCount = findViewById(R.id.tvStudiesTodayCount);
        if (tvStudiesCount != null) {
            tvStudiesCount.setText(String.valueOf(completedCount));
        }
    }
}
