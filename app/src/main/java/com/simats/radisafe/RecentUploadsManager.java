package com.simats.radisafe;

import java.util.ArrayList;
import java.util.List;

public class RecentUploadsManager {
    private static RecentUploadsManager instance;
    private List<UploadItem> uploads;

    public static class UploadItem {
        public String fileName;
        public String size;
        public String time;

        public UploadItem(String fileName, String size, String time) {
            this.fileName = fileName;
            this.size = size;
            this.time = time;
        }
    }

    private RecentUploadsManager() {
        uploads = new ArrayList<>();
        // Add some initial mock data
        uploads.add(new UploadItem("Chest_PA_001.dcm", "12 MB", "1h ago"));
        uploads.add(new UploadItem("Head_CT_Seq.dcm", "45 MB", "3h ago"));
    }

    public static synchronized RecentUploadsManager getInstance() {
        if (instance == null) {
            instance = new RecentUploadsManager();
        }
        return instance;
    }

    public List<UploadItem> getUploads() {
        return uploads;
    }

    public void addUpload(String fileName, String size, String time) {
        uploads.add(0, new UploadItem(fileName, size, time));
    }
}
