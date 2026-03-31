package com.simats.radisafe;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class StudyManager {
    private static final String PREF_NAME = "StudyPrefs";
    private static final String KEY_STUDIES = "recent_studies";
    private final SharedPreferences prefs;
    private final Gson gson;

    public static class PatientStudy {
        public int patientId;
        public String modality;
        public String region;
        public int kvp;
        public int mas;
        public int reduction;
        public double msv;
        public String status; // CALIBRATED, COMPLETED
        public long timestamp;

        public PatientStudy(int patientId, String modality, String region, int kvp, int mas, int reduction, double msv, String status) {
            this.patientId = patientId;
            this.modality = modality;
            this.region = region;
            this.kvp = kvp;
            this.mas = mas;
            this.reduction = reduction;
            this.msv = msv;
            this.status = status;
            this.timestamp = System.currentTimeMillis();
        }
    }

    public StudyManager(Context context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    public void saveStudy(PatientStudy study) {
        List<PatientStudy> studies = getStudies();
        
        // Update existing if same patient and modality
        boolean updated = false;
        for (int i = 0; i < studies.size(); i++) {
            if (studies.get(i).patientId == study.patientId) {
                studies.set(i, study);
                updated = true;
                break;
            }
        }
        
        if (!updated) {
            studies.add(0, study); // Add to top
        }
        
        // Limit to 10
        if (studies.size() > 10) {
            studies = studies.subList(0, 10);
        }
        
        prefs.edit().putString(KEY_STUDIES, gson.toJson(studies)).apply();
    }

    public List<PatientStudy> getStudies() {
        String json = prefs.getString(KEY_STUDIES, null);
        if (json == null) return new ArrayList<>();
        
        Type listType = new TypeToken<ArrayList<PatientStudy>>(){}.getType();
        return gson.fromJson(json, listType);
    }

    public void finalizeStudy(int patientId) {
        List<PatientStudy> studies = getStudies();
        for (PatientStudy s : studies) {
            if (s.patientId == patientId) {
                s.status = "COMPLETED";
                break;
            }
        }
        prefs.edit().putString(KEY_STUDIES, gson.toJson(studies)).apply();
    }
}
