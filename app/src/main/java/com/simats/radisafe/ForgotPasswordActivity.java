package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        findViewById(R.id.llBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getOnBackPressedDispatcher().onBackPressed();
            }
        });

        Button btnSendCode = findViewById(R.id.btnSendCode);
        final android.widget.EditText etEmail = findViewById(R.id.etEmail);

        btnSendCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString().trim();
                
                if (email.isEmpty()) {
                    Toast.makeText(ForgotPasswordActivity.this, "Please enter your email", Toast.LENGTH_SHORT).show();
                    return;
                }

                btnSendCode.setEnabled(false);
                btnSendCode.setText("Sending...");

                com.simats.radisafe.api.ForgotPasswordRequest request = new com.simats.radisafe.api.ForgotPasswordRequest(email);
                com.simats.radisafe.api.RetrofitClient.getApiService().forgotPassword(request).enqueue(new retrofit2.Callback<com.simats.radisafe.api.MessageResponse>() {
                    @Override
                    public void onResponse(retrofit2.Call<com.simats.radisafe.api.MessageResponse> call, retrofit2.Response<com.simats.radisafe.api.MessageResponse> response) {
                        btnSendCode.setEnabled(true);
                        btnSendCode.setText("Send Reset Code");
                        
                        // Parse error msg if any
                        String errorMsg = "Failed to send reset code";
                        if (!response.isSuccessful()) {
                            try {
                                if (response.errorBody() != null) {
                                    errorMsg = response.errorBody().string();
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }

                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(ForgotPasswordActivity.this, "Reset code is sent", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(ForgotPasswordActivity.this, VerifyEmailActivity.class);
                            intent.putExtra("USER_EMAIL", email);
                            startActivity(intent);
                        } else {

                            if (errorMsg.contains("User with this email not found")) {
                                Toast.makeText(ForgotPasswordActivity.this, "Email not registered", Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(ForgotPasswordActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                            }
                        }
                    }

                    @Override
                    public void onFailure(retrofit2.Call<com.simats.radisafe.api.MessageResponse> call, Throwable t) {
                        btnSendCode.setEnabled(true);
                        btnSendCode.setText("Send Reset Code");
                        String errorMsg = t.getMessage();
                        if (errorMsg != null && errorMsg.contains("Backend error")) {
                            Toast.makeText(ForgotPasswordActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(ForgotPasswordActivity.this, "Network Error: Please check your internet or Ngrok tunnel", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });
    }
}

