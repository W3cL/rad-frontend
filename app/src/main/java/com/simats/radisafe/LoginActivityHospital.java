package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.simats.radisafe.api.AuthResponse;
import com.simats.radisafe.api.LoginRequest;
import com.simats.radisafe.api.RetrofitClient;
import com.simats.radisafe.api.UserResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivityHospital extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_hospital);

        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnSignIn = findViewById(R.id.btnSignIn);

        btnSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivityHospital.this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                    return;
                }

                btnSignIn.setEnabled(false);
                btnSignIn.setText("Signing in...");

                LoginRequest request = new LoginRequest(email, password);
                RetrofitClient.getApiService().login(request).enqueue(new Callback<AuthResponse>() {
                    @Override
                    public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                        btnSignIn.setEnabled(true);
                        btnSignIn.setText("Sign In");

                        if (response.isSuccessful() && response.body() != null) {
                            AuthResponse auth = response.body();
                            UserManager userManager = UserManager.getInstance(LoginActivityHospital.this);
                            userManager.setToken(auth.getToken());
                            userManager.setLoggedIn(true);
                            
                            UserResponse user = auth.getUser();
                            userManager.setName(user.getFullName());
                            userManager.setEmail(user.getEmail());
                            userManager.setHospital(user.getHospital());
                            userManager.setSpecialty(user.getSpecialty());
                            userManager.setLicense(user.getLicenseNumber());
                            userManager.setExperience(user.getExperience());
                            userManager.setGender(user.getGender());
                            userManager.setPhone(user.getPhone());

                            String message = auth.getMessage();
                            if (message == null || message.isEmpty()) message = "Sign-in successful!";
                            Toast.makeText(LoginActivityHospital.this, message, Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(LoginActivityHospital.this, MainActivity.class);
                            startActivity(intent);
                            finish();
                        } else {
                            String errorMsg = "Invalid credentials or server error";
                            try {
                                if (response.errorBody() != null) {
                                    String rawError = response.errorBody().string();
                                    if (rawError.contains("Unable to log in with provided credentials.")) {
                                        errorMsg = "Incorrect password";
                                    } else {
                                        errorMsg = rawError;
                                    }
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            Toast.makeText(LoginActivityHospital.this, errorMsg, Toast.LENGTH_LONG).show();
                        }

                    }

                    @Override
                    public void onFailure(Call<AuthResponse> call, Throwable t) {
                        btnSignIn.setEnabled(true);
                        btnSignIn.setText("Sign In");
                        String errorMsg = t.getMessage();
                        if (errorMsg != null && errorMsg.contains("Backend error")) {
                            Toast.makeText(LoginActivityHospital.this, errorMsg, Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(LoginActivityHospital.this, "Network Error: Please check your internet or Ngrok tunnel", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });

        findViewById(R.id.llSSO).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivityHospital.this, SSOLoginActivity.class);
                startActivity(intent);
            }
        });

        findViewById(R.id.tvForgotPassword).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivityHospital.this, ForgotPasswordActivity.class);
                startActivity(intent);
            }
        });

        findViewById(R.id.tvCreateAccount).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivityHospital.this, CreateAccountActivity.class);
                startActivity(intent);
            }
        });
    }
}
