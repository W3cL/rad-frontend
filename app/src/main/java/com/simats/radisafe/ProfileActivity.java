package com.simats.radisafe;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.simats.radisafe.api.RetrofitClient;
import com.simats.radisafe.api.UserResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private UserManager userManager;
    private EditText etName, etEmail, etPhone, etLicense, etExperience, etSpecialty, etHospital;
    private TextView tvProfileName, tvProfileInitials, tvProfileSpecialty, tvProfileHospital;
    private TextView btnMale, btnFemale, btnEditProfile;
    private boolean isEditMode = false;
    private boolean isSyncing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        userManager = UserManager.getInstance(this);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etLicense = findViewById(R.id.etLicense);
        etExperience = findViewById(R.id.etExperience);
        etSpecialty = findViewById(R.id.etSpecialty);
        etHospital = findViewById(R.id.etHospital);
        
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileInitials = findViewById(R.id.tvProfileInitials);
        tvProfileSpecialty = findViewById(R.id.tvProfileSpecialty);
        tvProfileHospital = findViewById(R.id.tvProfileHospital);
        
        btnMale = findViewById(R.id.btnMale);
        btnFemale = findViewById(R.id.btnFemale);
        btnEditProfile = findViewById(R.id.btnEditProfile);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnNotifications).setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(this, NotificationsActivity.class);
            startActivity(intent);
        });
        
        btnEditProfile.setOnClickListener(v -> toggleEditMode());

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show();
            userManager.logout();
            android.content.Intent intent = new android.content.Intent(this, LoginActivityHospital.class);
            intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // Individual Edit Triggers
        findViewById(R.id.btnEditName).setOnClickListener(v -> enterEditModeAndFocus(etName));
        findViewById(R.id.btnEditGender).setOnClickListener(v -> {
            if (!isEditMode) {
                isEditMode = true;
                updateEditModeUI();
            }
            Toast.makeText(this, "Gender selection unlocked", Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.btnEditEmail).setOnClickListener(v -> enterEditModeAndFocus(etEmail));
        findViewById(R.id.btnEditPhone).setOnClickListener(v -> enterEditModeAndFocus(etPhone));
        findViewById(R.id.btnEditLicense).setOnClickListener(v -> enterEditModeAndFocus(etLicense));
        findViewById(R.id.btnEditExperience).setOnClickListener(v -> enterEditModeAndFocus(etExperience));
        findViewById(R.id.btnEditSpecialty).setOnClickListener(v -> enterEditModeAndFocus(etSpecialty));
        findViewById(R.id.btnEditHospital).setOnClickListener(v -> enterEditModeAndFocus(etHospital));

        setupProfile();
        loadProfileFromBackend();
        updateEditModeUI();
    }

    private void enterEditModeAndFocus(android.view.View field) {
        if (!isEditMode) {
            isEditMode = true;
            updateEditModeUI();
        }
        field.requestFocus();
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(field, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
    }

    private void toggleEditMode() {
        if (isEditMode) {
            saveProfileToBackend();
            isEditMode = false;
        } else {
            isEditMode = true;
            etName.requestFocus();
        }
        updateEditModeUI();
    }

    private void updateEditModeUI() {
        boolean editable = isEditMode;
        setFieldEditable(etName, editable);
        setFieldEditable(etEmail, editable);
        setFieldEditable(etPhone, editable);
        setFieldEditable(etLicense, editable);
        setFieldEditable(etExperience, editable);
        setFieldEditable(etSpecialty, editable);
        setFieldEditable(etHospital, editable);
        btnMale.setClickable(editable);
        btnFemale.setClickable(editable);
        if (isEditMode) {
            btnEditProfile.setText("Save Profile");
        } else {
            btnEditProfile.setText("Edit Profile");
        }
    }

    private void setFieldEditable(EditText editText, boolean editable) {
        editText.setFocusable(editable);
        editText.setFocusableInTouchMode(editable);
        editText.setCursorVisible(editable);
    }

    private void setupProfile() {
        etName.setText(userManager.getName());
        etEmail.setText(userManager.getEmail());
        etPhone.setText(userManager.getPhone());
        etLicense.setText(userManager.getLicense());
        etExperience.setText(userManager.getExperience());
        etSpecialty.setText(userManager.getSpecialty());
        etHospital.setText(userManager.getHospital());
        updateNameUI(userManager.getName());
        updateSpecialtyUI(userManager.getSpecialty());
        updateHospitalUI(userManager.getHospital());
        updateGenderUI(userManager.getGender());
        btnMale.setOnClickListener(v -> handleGenderSelection("Male"));
        btnFemale.setOnClickListener(v -> handleGenderSelection("Female"));
    }

    private void loadProfileFromBackend() {
        String token = "Token " + userManager.getToken();
        RetrofitClient.getApiService().getProfile(token).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserResponse profile = response.body();
                    userManager.setName(profile.getFullName());
                    userManager.setEmail(profile.getEmail());
                    userManager.setPhone(profile.getPhone());
                    userManager.setLicense(profile.getLicenseNumber());
                    userManager.setExperience(profile.getExperience());
                    userManager.setSpecialty(profile.getSpecialty());
                    userManager.setHospital(profile.getHospital());
                    userManager.setGender(profile.getGender());
                    setupProfile(); // Re-populate UI
                }
            }
            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                String errorMsg = t.getMessage();
                if (errorMsg != null && errorMsg.contains("Backend error")) {
                    Toast.makeText(ProfileActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void saveProfileToBackend() {
        if (isSyncing) return;
        isSyncing = true;
        Toast.makeText(this, "Syncing Profile...", Toast.LENGTH_SHORT).show();
        
        btnEditProfile.setEnabled(false);

        UserResponse updateReq = new UserResponse();
        updateReq.setFullName(etName.getText().toString().trim());
        updateReq.setEmail(etEmail.getText().toString().trim());
        updateReq.setPhone(etPhone.getText().toString().trim());
        updateReq.setLicenseNumber(etLicense.getText().toString().trim());
        updateReq.setExperience(etExperience.getText().toString().trim());
        updateReq.setSpecialty(etSpecialty.getText().toString().trim());
        updateReq.setHospital(etHospital.getText().toString().trim());
        
        // Use userManager gender state
        updateReq.setGender(userManager.getGender());

        String token = "Token " + userManager.getToken();
        RetrofitClient.getApiService().updateProfile(token, updateReq).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                isSyncing = false;
                btnEditProfile.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    UserResponse profile = response.body();
                    // Update Local
                    userManager.setName(profile.getFullName());
                    userManager.setEmail(profile.getEmail());
                    userManager.setPhone(profile.getPhone());
                    userManager.setLicense(profile.getLicenseNumber());
                    userManager.setExperience(profile.getExperience());
                    userManager.setSpecialty(profile.getSpecialty());
                    userManager.setHospital(profile.getHospital());
                    userManager.setGender(profile.getGender());
                    
                    setupProfile(); // Re-render UI tightly around valid backend data
                    Toast.makeText(ProfileActivity.this, "Profile Saved Successfully!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ProfileActivity.this, "Failed to save profile.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                isSyncing = false;
                btnEditProfile.setEnabled(true);
                String errorMsg = t.getMessage();
                if (errorMsg != null && errorMsg.contains("Backend error")) {
                    Toast.makeText(ProfileActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(ProfileActivity.this, "Network Error: Please check your internet or Ngrok tunnel", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void handleGenderSelection(String gender) {
        userManager.setGender(gender);
        updateGenderUI(gender);
    }

    private void updateNameUI(String name) {
        tvProfileName.setText("Dr. " + name);
        tvProfileInitials.setText(userManager.getInitials());
    }

    private void updateSpecialtyUI(String specialty) {
        tvProfileSpecialty.setText(specialty);
    }

    private void updateHospitalUI(String hospital) {
        tvProfileHospital.setText(hospital);
    }

    private void updateGenderUI(String gender) {
        if (gender.equals("Male")) {
            btnMale.setBackgroundResource(R.drawable.bg_gender_selected);
            btnMale.setTextColor(android.graphics.Color.parseColor("#2563EB"));
            btnFemale.setBackgroundResource(R.drawable.bg_gender_unselected);
            btnFemale.setTextColor(getResources().getColor(R.color.onboarding_description));
        } else {
            btnFemale.setBackgroundResource(R.drawable.bg_gender_selected);
            btnFemale.setTextColor(android.graphics.Color.parseColor("#2563EB"));
            btnMale.setBackgroundResource(R.drawable.bg_gender_unselected);
            btnMale.setTextColor(getResources().getColor(R.color.onboarding_description));
        }
    }
}
