package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AnalyticsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        TextView tabWeek = findViewById(R.id.tabWeek);
        TextView tabMonth = findViewById(R.id.tabMonth);
        TextView tabYear = findViewById(R.id.tabYear);

        tabWeek.setOnClickListener(v -> updatePeriodUI("Week", tabWeek, tabMonth, tabYear));
        tabMonth.setOnClickListener(v -> updatePeriodUI("Month", tabWeek, tabMonth, tabYear));
        tabYear.setOnClickListener(v -> updatePeriodUI("Year", tabWeek, tabMonth, tabYear));

        // Initialize with passed period or default to Month
        String startingPeriod = getIntent().getStringExtra("selected_period");
        if (startingPeriod == null) startingPeriod = "Month";
        
        if (startingPeriod.equals("Week")) updatePeriodUI("Week", tabWeek, tabMonth, tabYear);
        else if (startingPeriod.equals("Year")) updatePeriodUI("Year", tabYear, tabWeek, tabMonth);
        else updatePeriodUI("Month", tabMonth, tabWeek, tabYear);

        // Make the whole layout clickable to proceed to Performance Screen for demo purposes
        View parentView = (View) findViewById(R.id.tabContainer).getParent();
        if (parentView != null) {
            parentView.setOnClickListener(v -> {
                Intent intent = new Intent(this, PerformanceActivity.class);
                startActivity(intent);
            });
        }
    }

    private void updatePeriodUI(String period, TextView selected, TextView... others) {
        selected.setBackgroundResource(R.drawable.bg_tab_selected);
        selected.setTextColor(getResources().getColor(R.color.tab_active_bg));
        selected.setTypeface(null, android.graphics.Typeface.BOLD);

        for (TextView other : others) {
            // Use typed values to get the selectable item background attribute for ripples
            android.util.TypedValue outValue = new android.util.TypedValue();
            getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true);
            other.setBackgroundResource(outValue.resourceId);
            
            other.setTextColor(getResources().getColor(R.color.text_gray));
            other.setTypeface(null, android.graphics.Typeface.NORMAL);
        }

        updateData(period);
    }

    private void updateData(String period) {
        TextView tvTotalStudies = findViewById(R.id.tvTotalStudies);
        TextView tvTotalStudiesTrend = findViewById(R.id.tvTotalStudiesTrend);
        TextView tvAvgReduction = findViewById(R.id.tvAvgReduction);
        TextView tvAvgReductionTrend = findViewById(R.id.tvAvgReductionTrend);

        // Chart elements
        TextView l1 = findViewById(R.id.chartLabel1), l2 = findViewById(R.id.chartLabel2), l3 = findViewById(R.id.chartLabel3),
                 l4 = findViewById(R.id.chartLabel4), l5 = findViewById(R.id.chartLabel5), l6 = findViewById(R.id.chartLabel6);
        
        View b1 = findViewById(R.id.chartBar1), b2 = findViewById(R.id.chartBar2), b3 = findViewById(R.id.chartBar3),
                          b4 = findViewById(R.id.chartBar4), b5 = findViewById(R.id.chartBar5), b6 = findViewById(R.id.chartBar6);

        TextView v1 = findViewById(R.id.chartValue1), v2 = findViewById(R.id.chartValue2), v3 = findViewById(R.id.chartValue3),
                 v4 = findViewById(R.id.chartValue4), v5 = findViewById(R.id.chartValue5), v6 = findViewById(R.id.chartValue6);

        if (period.equals("Week")) {
            tvTotalStudies.setText("324");
            tvTotalStudiesTrend.setText("+5% vs last week");
            tvAvgReduction.setText("22%");
            tvAvgReductionTrend.setText("+3% vs last week");

            l1.setText("W1"); l2.setText("W2"); l3.setText("W3"); l4.setText("W4"); l5.setText("W5"); l6.setText("W6");
            v1.setText("4.8"); v2.setText("4.6"); v3.setText("4.5"); v4.setText("4.2"); v5.setText("4.0"); v6.setText("3.8");
            setBarHeight(b1, 160); setBarHeight(b2, 145); setBarHeight(b3, 140); setBarHeight(b4, 125); setBarHeight(b5, 115); setBarHeight(b6, 105);
        } else if (period.equals("Month")) {
            tvTotalStudies.setText("1,248");
            tvTotalStudiesTrend.setText("+12% vs last mo");
            tvAvgReduction.setText("18%");
            tvAvgReductionTrend.setText("+2% vs last mo");

            l1.setText("Jan"); l2.setText("Feb"); l3.setText("Mar"); l4.setText("Apr"); l5.setText("May"); l6.setText("Jun");
            v1.setText("4.5"); v2.setText("4.2"); v3.setText("3.8"); v4.setText("3.5"); v5.setText("3.2"); v6.setText("3.0");
            setBarHeight(b1, 140); setBarHeight(b2, 125); setBarHeight(b3, 105); setBarHeight(b4, 95); setBarHeight(b5, 85); setBarHeight(b6, 75);
        } else {
            tvTotalStudies.setText("14,820");
            tvTotalStudiesTrend.setText("+8% vs last yr");
            tvAvgReduction.setText("20%");
            tvAvgReductionTrend.setText("+4% vs last yr");

            l1.setText("2019"); l2.setText("2020"); l3.setText("2021"); l4.setText("2022"); l5.setText("2023"); l6.setText("2024");
            v1.setText("5.2"); v2.setText("5.0"); v3.setText("4.8"); v4.setText("4.5"); v5.setText("4.3"); v6.setText("4.1");
            setBarHeight(b1, 180); setBarHeight(b2, 170); setBarHeight(b3, 160); setBarHeight(b4, 145); setBarHeight(b5, 135); setBarHeight(b6, 125);
        }
    }

    private void setBarHeight(View bar, int dp) {
        android.view.ViewGroup.LayoutParams params = bar.getLayoutParams();
        params.height = (int) (dp * getResources().getDisplayMetrics().density);
        bar.setLayoutParams(params);
    }
}
