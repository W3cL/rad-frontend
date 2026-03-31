package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.simats.radisafe.api.RetrofitClient;
import com.simats.radisafe.api.UserResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.widget.EditText;
import android.widget.TextView;

public class PreferencesActivity extends AppCompatActivity {
    private androidx.appcompat.widget.SwitchCompat switchEmailNotifications;
    private TextView tvProfileInitials, tvProfileName, tvProfileRole;
    private EditText etProfileEmail, etProfilePhone;
    private UserManager userManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preferences);
        
        userManager = UserManager.getInstance(this);
        switchEmailNotifications = findViewById(R.id.switchEmailNotifications);
        tvProfileInitials = findViewById(R.id.tvProfileInitials);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileRole = findViewById(R.id.tvProfileRole);
        etProfileEmail = findViewById(R.id.etProfileEmail);
        etProfilePhone = findViewById(R.id.etProfilePhone);

        // Pre-fill from local cache if available immediately
        if (tvProfileName != null && userManager.getName() != null) {
            tvProfileName.setText(userManager.getName());
            tvProfileInitials.setText(userManager.getInitials());
        }
        if (etProfileEmail != null && userManager.getEmail() != null) {
            etProfileEmail.setText(userManager.getEmail());
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getOnBackPressedDispatcher().onBackPressed();
            }
        });

        loadProfileSettings();

        findViewById(R.id.btnSave).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfileSettings();
            }
        });
    }

    private void loadProfileSettings() {
        if (!userManager.isLoggedIn()) return;
        
        String token = "Token " + userManager.getToken();
        RetrofitClient.getApiService().getProfile(token).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserResponse user = response.body();
                    if (switchEmailNotifications != null) {
                        switchEmailNotifications.setChecked(user.isEmailNotifications());
                    }
                    if (tvProfileName != null && user.getFullName() != null) {
                        tvProfileName.setText(user.getFullName());
                        userManager.setName(user.getFullName()); // sync cache
                        tvProfileInitials.setText(userManager.getInitials());
                    }
                    if (tvProfileRole != null && user.getRole() != null && !user.getRole().isEmpty()) {
                        tvProfileRole.setText(user.getRole());
                    }
                    if (etProfileEmail != null && user.getEmail() != null) {
                        etProfileEmail.setText(user.getEmail());
                    }
                    if (etProfilePhone != null && user.getPhone() != null) {
                        etProfilePhone.setText(user.getPhone());
                    }
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                String errorMsg = t.getMessage();
                if (errorMsg != null && errorMsg.contains("Backend error")) {
                    Toast.makeText(PreferencesActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void saveProfileSettings() {
        if (!userManager.isLoggedIn() || switchEmailNotifications == null) {
            navigateNext();
            return;
        }

        findViewById(R.id.btnSave).setEnabled(false);
        Toast.makeText(this, "Saving preferences...", Toast.LENGTH_SHORT).show();

        UserResponse updateReq = new UserResponse();
        updateReq.setEmailNotifications(switchEmailNotifications.isChecked());

        String token = "Token " + userManager.getToken();
        RetrofitClient.getApiService().updateProfile(token, updateReq).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                findViewById(R.id.btnSave).setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    String serverMessage = response.body().getMessage();
                    if (serverMessage == null || serverMessage.isEmpty()) {
                        serverMessage = "Preferences saved successfully";
                    }
                    Toast.makeText(PreferencesActivity.this, serverMessage, Toast.LENGTH_SHORT).show();
                    navigateNext();
                } else {
                    Toast.makeText(PreferencesActivity.this, "Failed to save settings to server", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                findViewById(R.id.btnSave).setEnabled(true);
                String errorMsg = t.getMessage();
                if (errorMsg != null && errorMsg.contains("Backend error")) {
                    Toast.makeText(PreferencesActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(PreferencesActivity.this, "Network error: Please check your internet or Ngrok tunnel", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    
    private void navigateNext() {
        Intent intent = new Intent(PreferencesActivity.this, HospitalSetupActivity.class);
        startActivity(intent);
    }
}

