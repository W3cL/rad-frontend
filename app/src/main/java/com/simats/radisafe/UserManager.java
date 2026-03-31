package com.simats.radisafe;

import android.content.Context;
import android.content.SharedPreferences;

public class UserManager {
    private static UserManager instance;
    private SharedPreferences prefs;
    private static final String PREF_NAME = "RadiSafeUserPrefs";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_GENDER = "user_gender";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_PHONE = "user_phone";
    private static final String KEY_LICENSE = "user_license";
    private static final String KEY_EXPERIENCE = "user_experience";
    private static final String KEY_SPECIALTY = "user_specialty";
    private static final String KEY_HOSPITAL = "user_hospital";
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    private UserManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized UserManager getInstance(Context context) {
        if (instance == null) {
            instance = new UserManager(context);
        }
        return instance;
    }

    public String getName() {
        return prefs.getString(KEY_NAME, "Sarah Smith");
    }

    public void setName(String name) {
        prefs.edit().putString(KEY_NAME, name).apply();
    }

    public String getGender() {
        return prefs.getString(KEY_GENDER, "Female");
    }

    public void setGender(String gender) {
        prefs.edit().putString(KEY_GENDER, gender).apply();
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "sarah.smith@hospital.com");
    }

    public void setEmail(String email) {
        prefs.edit().putString(KEY_EMAIL, email).apply();
    }

    public String getPhone() {
        return prefs.getString(KEY_PHONE, "+1 (555) 123-4567");
    }

    public void setPhone(String phone) {
        prefs.edit().putString(KEY_PHONE, phone).apply();
    }

    public String getLicense() {
        return prefs.getString(KEY_LICENSE, "MED-839201");
    }

    public void setLicense(String license) {
        prefs.edit().putString(KEY_LICENSE, license).apply();
    }

    public String getExperience() {
        return prefs.getString(KEY_EXPERIENCE, "8 Years");
    }

    public void setExperience(String experience) {
        prefs.edit().putString(KEY_EXPERIENCE, experience).apply();
    }

    public String getSpecialty() {
        return prefs.getString(KEY_SPECIALTY, "Radiologist");
    }

    public void setSpecialty(String specialty) {
        prefs.edit().putString(KEY_SPECIALTY, specialty).apply();
    }

    public String getHospital() {
        return prefs.getString(KEY_HOSPITAL, "City General Hospital");
    }

    public void setHospital(String hospital) {
        prefs.edit().putString(KEY_HOSPITAL, hospital).apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, "");
    }

    public void setToken(String token) {
        prefs.edit().putString(KEY_TOKEN, token).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void setLoggedIn(boolean isLoggedIn) {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, isLoggedIn).apply();
    }

    public void logout() {
        prefs.edit().clear().apply();
    }

    public String getInitials() {
        String name = getName();
        if (name == null || name.isEmpty()) return "SA";
        
        String[] parts = name.split(" ");
        StringBuilder initials = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                char firstChar = part.charAt(0);
                if (Character.isLetter(firstChar)) {
                    initials.append(Character.toUpperCase(firstChar));
                }
            }
            if (initials.length() >= 2) break;
        }
        return initials.length() > 0 ? initials.toString() : "SA";
    }
}
