package com.simats.radisafe;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class GenerateReportActivity extends AppCompatActivity {

    private TextView btnPDF, btnCSV, btnExcel;

    private int completedCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_generate_report);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        
        StudyManager studyManager = new StudyManager(this);
        completedCount = 0;
        for (StudyManager.PatientStudy s : studyManager.getStudies()) {
            if ("COMPLETED".equals(s.status)) completedCount++;
        }
        
        TextView tvTotal = findViewById(R.id.tvTotalStudiesReportCount);
        if (tvTotal != null) tvTotal.setText(String.valueOf(completedCount));

        findViewById(R.id.btnExport).setOnClickListener(v -> {
            generatePDF();
        });
    }

    private void generatePDF() {
        android.graphics.pdf.PdfDocument document = new android.graphics.pdf.PdfDocument();
        android.graphics.pdf.PdfDocument.PageInfo pageInfo = new android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create();
        android.graphics.pdf.PdfDocument.Page page = document.startPage(pageInfo);

        android.graphics.Canvas canvas = page.getCanvas();
        android.graphics.Paint paint = new android.graphics.Paint();
        
        paint.setTextSize(18f);
        paint.setFakeBoldText(true);
        canvas.drawText("RadiSafe - Dose Summary Report", 50, 50, paint);
        
        paint.setTextSize(12f);
        paint.setFakeBoldText(false);
        canvas.drawText("Report Type: Monthly Dose Summary", 50, 100, paint);
        canvas.drawText("Date Range: Last 30 Days", 50, 120, paint);
        canvas.drawText("Total Studies: " + completedCount, 50, 160, paint);
        canvas.drawText("Avg Dose: 3.2 mSv", 50, 180, paint);
        canvas.drawText("Alerts: 3", 50, 200, paint);
        
        canvas.drawText("Generated on: " + new java.util.Date().toString(), 50, 250, paint);

        document.finishPage(page);

        String fileName = "RadiSafe_Report_" + System.currentTimeMillis() + ".pdf";
        java.io.File downloadsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS);
        java.io.File file = new java.io.File(downloadsDir, fileName);

        try {
            document.writeTo(new java.io.FileOutputStream(file));
            Toast.makeText(this, "Report saved to Downloads: " + fileName, Toast.LENGTH_LONG).show();
            
            // Scan the file so it shows up in media gallery / file manager immediately
            android.media.MediaScannerConnection.scanFile(this, new String[]{file.getAbsolutePath()}, null, null);
            
        } catch (java.io.IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving report: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }

        document.close();
    }
}
