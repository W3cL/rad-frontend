package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import android.widget.EditText;
import com.simats.radisafe.api.RetrofitClient;
import com.simats.radisafe.api.SSOLoginRequest;
import com.simats.radisafe.api.AuthResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SSOLoginActivity extends AppCompatActivity {

    private EditText etDomain;
    private Button btnContinueSSO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sso_login);

        etDomain = findViewById(R.id.etDomain);
        btnContinueSSO = findViewById(R.id.btnContinueSSO);

        btnContinueSSO.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String domain = etDomain.getText().toString().trim();
                if (domain.isEmpty()) {
                    Toast.makeText(SSOLoginActivity.this, "Please enter a hospital domain", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                btnContinueSSO.setEnabled(false);
                btnContinueSSO.setText("Connecting...");

                SSOLoginRequest request = new SSOLoginRequest(domain);
                RetrofitClient.getApiService().ssoLogin(request).enqueue(new Callback<AuthResponse>() {
                    @Override
                    public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                        btnContinueSSO.setEnabled(true);
                        btnContinueSSO.setText("Continue to SSO");
                        
                        if (response.isSuccessful() && response.body() != null) {
                            String token = response.body().getToken();
                            UserManager userManager = UserManager.getInstance(SSOLoginActivity.this);
                            userManager.setToken(token);
                            
                            // Load basic defaults from the user object if present
                            if (response.body().getUser() != null) {
                                userManager.setName(response.body().getUser().getFullName());
                                userManager.setEmail(response.body().getUser().getEmail());
                            }
                            
                            userManager.setLoggedIn(true);
                            Toast.makeText(SSOLoginActivity.this, "SSO login successful", Toast.LENGTH_SHORT).show();
                            
                            Intent intent = new Intent(SSOLoginActivity.this, PreferencesActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        } else {
                            Toast.makeText(SSOLoginActivity.this, "Invalid domain or SSO error", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<AuthResponse> call, Throwable t) {
                        btnContinueSSO.setEnabled(true);
                        btnContinueSSO.setText("Continue to SSO");
                        String errorMsg = t.getMessage();
                        if (errorMsg != null && errorMsg.contains("Backend error")) {
                            Toast.makeText(SSOLoginActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(SSOLoginActivity.this, "Network error: Please check your internet or Ngrok tunnel", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });

        findViewById(R.id.tvBackToLogin).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getOnBackPressedDispatcher().onBackPressed();
            }
        });
    }
}
