package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.simats.radisafe.api.AuthResponse;
import com.simats.radisafe.api.RegisterRequest;
import com.simats.radisafe.api.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateAccountActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_account);

        ImageView ivBack = findViewById(R.id.ivBack);
        ivBack.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        final EditText etFullName = findViewById(R.id.etFullName);
        final EditText etEmailAddress = findViewById(R.id.etEmailAddress);
        final EditText etHospital = findViewById(R.id.etHospital);
        final EditText etRole = findViewById(R.id.etRole);
        final EditText etPassword = findViewById(R.id.etPassword);

        etRole.setOnClickListener(v -> showRoleSelector(etRole));

        Button btnCreateAccount = findViewById(R.id.btnCreateAccount);
        btnCreateAccount.setOnClickListener(v -> {
            String fullName = etFullName.getText().toString().trim();
            String email = etEmailAddress.getText().toString().trim();
            String hospital = etHospital.getText().toString().trim();
            String role = etRole.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (fullName.isEmpty() || email.isEmpty() || hospital.isEmpty() || role.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            btnCreateAccount.setEnabled(false);
            btnCreateAccount.setText("Creating Account...");

            RegisterRequest request = new RegisterRequest(email, password, fullName, hospital, role);
            RetrofitClient.getApiService().register(request).enqueue(new Callback<AuthResponse>() {
                @Override
                public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                    btnCreateAccount.setEnabled(true);
                    btnCreateAccount.setText("Create Account");

                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(CreateAccountActivity.this, "Account Created Successfully!", Toast.LENGTH_SHORT).show();
                        // Redirect to Login
                        finish();
                    } else {
                        String errorMsg = "Registration failed";
                        try {
                            if (response.errorBody() != null) {
                                errorMsg = response.errorBody().string();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        Toast.makeText(CreateAccountActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    }

                }

                @Override
                public void onFailure(Call<AuthResponse> call, Throwable t) {
                    btnCreateAccount.setEnabled(true);
                    btnCreateAccount.setText("Create Account");
                    String errorMsg = t.getMessage();
                    if (errorMsg != null && errorMsg.contains("Backend error")) {
                        Toast.makeText(CreateAccountActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(CreateAccountActivity.this, "Network Error: Please check your internet or Ngrok tunnel", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        });
    }

    private void showRoleSelector(final EditText etRole) {
        final String[] roles = {"Radiologist", "Clinician", "Technician", "Administrator", "Other"};
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Select Your Role");
        builder.setItems(roles, (dialog, which) -> etRole.setText(roles[which]));
        builder.show();
    }
}
