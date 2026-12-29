package com.example.attendancemanagementsystem.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.databinding.ActivityForgotPasswordBinding;
import com.example.attendancemanagementsystem.utils.LocalUserManager;

public class ForgotPasswordActivity extends AppCompatActivity {

    private ActivityForgotPasswordBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnSendReset.setOnClickListener(v -> handleResetPassword());
        binding.tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void handleResetPassword() {
        String email = binding.etEmail.getText().toString().trim();

        if (email.isEmpty()) {
            Toast.makeText(this, R.string.please_enter_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!LocalUserManager.isValidGmail(email)) {
            Toast.makeText(this, R.string.please_enter_valid_gmail, Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, R.string.password_reset_sent, Toast.LENGTH_LONG).show();
        finish();
    }
}
