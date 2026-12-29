package com.example.attendancemanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.databinding.ActivitySignUpBinding;
import com.example.attendancemanagementsystem.models.User;
import com.example.attendancemanagementsystem.utils.LocalUserManager;
import com.example.attendancemanagementsystem.utils.SessionManager;

public class SignUpActivity extends AppCompatActivity {

    private ActivitySignUpBinding binding;
    private SessionManager sessionManager;
    private LocalUserManager localUserManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignUpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        localUserManager = new LocalUserManager(this);

        setupRoleDropdown();

        binding.btnSignUp.setOnClickListener(v -> handleSignUp());
        binding.tvLoginLink.setOnClickListener(v -> finish());
    }

    private void setupRoleDropdown() {
        String[] roles = new String[]{
                getString(R.string.student),
                getString(R.string.teacher),
                getString(R.string.admin)
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, roles);
        binding.actvRole.setAdapter(adapter);
        binding.actvRole.setText(roles[0], false);
    }

    private String getSelectedRole() {
        String selected = binding.actvRole.getText().toString().trim();
        if (getString(R.string.teacher).equalsIgnoreCase(selected) || "TEACHER".equalsIgnoreCase(selected)) {
            return "TEACHER";
        } else if (getString(R.string.admin).equalsIgnoreCase(selected) || "ADMIN".equalsIgnoreCase(selected)) {
            return "ADMIN";
        } else {
            return "STUDENT";
        }
    }

    private void handleSignUp() {
        String name = binding.etName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.please_enter_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!LocalUserManager.isValidGmail(email)) {
            Toast.makeText(this, R.string.please_enter_valid_gmail, Toast.LENGTH_SHORT).show();
            return;
        }

        String role = getSelectedRole();
        boolean registered = localUserManager.registerUser(name, email, password, role);
        if (registered) {
            User user = localUserManager.authenticate(email, password);
            if (user != null) {
                sessionManager.createLoginSession(user.getId(), user.getName(), user.getRole());
                Toast.makeText(this, R.string.account_created_success, Toast.LENGTH_SHORT).show();
                navigateToDashboard(user.getRole());
            }
        } else {
            Toast.makeText(this, R.string.please_enter_valid_gmail, Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToDashboard(String role) {
        Intent intent;
        if ("ADMIN".equalsIgnoreCase(role)) {
            intent = new Intent(this, AdminDashboardActivity.class);
        } else if ("TEACHER".equalsIgnoreCase(role)) {
            intent = new Intent(this, TeacherDashboardActivity.class);
        } else {
            intent = new Intent(this, StudentMainActivity.class);
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
