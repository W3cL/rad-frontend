package com.simats.radisafe;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class VerifyEmailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_email);

        findViewById(R.id.ivBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getOnBackPressedDispatcher().onBackPressed();
            }
        });

        String userEmail = getIntent().getStringExtra("USER_EMAIL");
        if (userEmail != null && !userEmail.isEmpty()) {
            android.widget.TextView tvEmail = findViewById(R.id.tvEmail);
            if (tvEmail != null) {
                tvEmail.setText(userEmail);
            }
        }

        setupOtpInputs();

        findViewById(R.id.btnVerify).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(VerifyEmailActivity.this, CreateNewPasswordActivity.class);
                startActivity(intent);
            }
        });
    }

    private void setupOtpInputs() {
        final EditText et1 = findViewById(R.id.etOtp1);
        final EditText et2 = findViewById(R.id.etOtp2);
        final EditText et3 = findViewById(R.id.etOtp3);
        final EditText et4 = findViewById(R.id.etOtp4);

        et1.addTextChangedListener(new OtpTextWatcher(et1, et2));
        et2.addTextChangedListener(new OtpTextWatcher(et2, et3));
        et3.addTextChangedListener(new OtpTextWatcher(et3, et4));
        et4.addTextChangedListener(new OtpTextWatcher(et4, null));
    }

    private class OtpTextWatcher implements TextWatcher {
        private final View currentView;
        private final View nextView;

        public OtpTextWatcher(View currentView, View nextView) {
            this.currentView = currentView;
            this.nextView = nextView;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void afterTextChanged(Editable s) {
            if (s.length() == 1) {
                if (nextView != null) {
                    nextView.requestFocus();
                } else {
                    // All 4 digits entered, transition to New Password screen
                    Intent intent = new Intent(VerifyEmailActivity.this, CreateNewPasswordActivity.class);
                    startActivity(intent);
                }
            }
        }
    }
}
