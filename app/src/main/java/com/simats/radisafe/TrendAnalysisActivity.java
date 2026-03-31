package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class TrendAnalysisActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trend_analysis);

        TextView tabCT = findViewById(R.id.tabCT);
        TextView tabXRay = findViewById(R.id.tabXRay);

        TextView tvPeriodValue = findViewById(R.id.tvPeriodValue);
        findViewById(R.id.cardPeriod).setOnClickListener(v -> {
            android.widget.PopupMenu popup = new android.widget.PopupMenu(this, v);
            popup.getMenu().add("Last 6 Weeks");
            popup.getMenu().add("Last 6 Months");
            popup.getMenu().add("Last 6 Years");

            popup.setOnMenuItemClickListener(item -> {
                String selected = item.getTitle().toString();
                tvPeriodValue.setText(selected);
                
                // Update description based on period
                String modality = tabCT.getCurrentTextColor() == getResources().getColor(R.color.tab_active_bg) ? "CT" : "X-Ray";
                updateTrendDescription(modality, selected);
                return true;
            });
            popup.show();
        });

        tabCT.setOnClickListener(v -> {
            tabCT.setBackgroundResource(R.drawable.bg_tab_selected);
            tabCT.setTextColor(getResources().getColor(R.color.tab_active_bg));
            tabCT.setTypeface(null, android.graphics.Typeface.BOLD);

            tabXRay.setBackground(null);
            tabXRay.setTextColor(getResources().getColor(R.color.text_gray));
            tabXRay.setTypeface(null, android.graphics.Typeface.NORMAL);

            updateTrendDescription("CT", tvPeriodValue.getText().toString());
        });

        tabXRay.setOnClickListener(v -> {
            tabXRay.setBackgroundResource(R.drawable.bg_tab_selected);
            tabXRay.setTextColor(getResources().getColor(R.color.tab_active_bg));
            tabXRay.setTypeface(null, android.graphics.Typeface.BOLD);

            tabCT.setBackground(null);
            tabCT.setTextColor(getResources().getColor(R.color.text_gray));
            tabCT.setTypeface(null, android.graphics.Typeface.NORMAL);

            updateTrendDescription("X-Ray", tvPeriodValue.getText().toString());
        });

        // Make chart area clickable to proceed
        ((View) findViewById(R.id.tabContainer).getParent()).setOnClickListener(v -> {
            Intent intent = new Intent(this, AnalyticsActivity.class);
            String currentPeriod = tvPeriodValue.getText().toString();
            String periodKey = "Month";
            if (currentPeriod.contains("Weeks")) periodKey = "Week";
            else if (currentPeriod.contains("Years")) periodKey = "Year";
            
            intent.putExtra("selected_period", periodKey);
            startActivity(intent);
        });
    }

    private void updateTrendDescription(String modality, String period) {
        TextView tvTrendDescription = findViewById(R.id.tvTrendDescription);
        String unit = period.toLowerCase().contains("year") ? "years" : (period.toLowerCase().contains("week") ? "weeks" : "months");
        String reduction = modality.equals("CT") ? "15%" : "12%";
        String score = modality.equals("CT") ? "4.2/5" : "4.5/5";
        
        tvTrendDescription.setText("Over the " + period.toLowerCase() + ", average " + modality + " dose has decreased by " + reduction + " while image quality scores have remained stable at " + score + ".");
    }
}
