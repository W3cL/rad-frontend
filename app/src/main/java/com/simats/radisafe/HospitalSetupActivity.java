package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import android.widget.EditText;
import com.simats.radisafe.api.HospitalSetupRequest;
import com.simats.radisafe.api.RetrofitClient;
import com.simats.radisafe.api.UserResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HospitalSetupActivity extends AppCompatActivity {

    private EditText etInstitutionName, etDepartment, etAddress, etAerbLicense, etCtUnits, etXrayUnits, etAdminContact;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hospital_setup);

        etInstitutionName = findViewById(R.id.etInstitutionName);
        etDepartment = findViewById(R.id.etDepartment);
        etAddress = findViewById(R.id.etAddress);
        etAerbLicense = findViewById(R.id.etAerbLicense);
        etCtUnits = findViewById(R.id.etCtUnits);
        etXrayUnits = findViewById(R.id.etXrayUnits);
        etAdminContact = findViewById(R.id.etAdminContact);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getOnBackPressedDispatcher().onBackPressed();
            }
        });

        findViewById(R.id.btnSaveSetup).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveSetup();
            }
        });
    }

    private void saveSetup() {
        String hospital = etInstitutionName.getText().toString();
        String department = etDepartment.getText().toString();
        String address = etAddress.getText().toString();
        String license = etAerbLicense.getText().toString();
        String ctUnitsStr = etCtUnits.getText().toString();
        String xrayUnitsStr = etXrayUnits.getText().toString();
        String adminContact = etAdminContact.getText().toString();

        if (hospital.isEmpty()) {
            Toast.makeText(this, "Please enter Institution Name", Toast.LENGTH_SHORT).show();
            return;
        }

        int ctUnits = ctUnitsStr.isEmpty() ? 0 : Integer.parseInt(ctUnitsStr);
        int xrayUnits = xrayUnitsStr.isEmpty() ? 0 : Integer.parseInt(xrayUnitsStr);

        HospitalSetupRequest request = new HospitalSetupRequest(hospital, department, address, license, ctUnits, xrayUnits, adminContact);

        findViewById(R.id.btnSaveSetup).setEnabled(false);
        String token = UserManager.getInstance(this).getToken();

        RetrofitClient.getApiService()
                .saveHospitalSetup("Token " + token, request)
                .enqueue(new Callback<UserResponse>() {
                    @Override
                    public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                        findViewById(R.id.btnSaveSetup).setEnabled(true);
                        if (response.isSuccessful() && response.body() != null) {
                            String message = response.body().getMessage();
                            if (message == null || message.isEmpty()) message = "Setup saved successfully";
                            Toast.makeText(HospitalSetupActivity.this, message, Toast.LENGTH_SHORT).show();
                            
                            Intent intent = new Intent(HospitalSetupActivity.this, MainActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(HospitalSetupActivity.this, "Failed to save setup", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<UserResponse> call, Throwable t) {
                        findViewById(R.id.btnSaveSetup).setEnabled(true);
                        String errorMsg = t.getMessage();
                        if (errorMsg != null && errorMsg.contains("Backend error")) {
                            Toast.makeText(HospitalSetupActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(HospitalSetupActivity.this, "Network Error: Please check your internet or Ngrok tunnel", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}
