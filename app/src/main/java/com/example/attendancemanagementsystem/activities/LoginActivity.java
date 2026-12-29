package com.example.attendancemanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.databinding.ActivityLoginBinding;
import com.example.attendancemanagementsystem.models.User;
import com.example.attendancemanagementsystem.utils.LocalUserManager;
import com.example.attendancemanagementsystem.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private SessionManager sessionManager;
    private LocalUserManager localUserManager;
    private String selectedRole = "TEACHER";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        localUserManager = new LocalUserManager(this);

        if (sessionManager.isLoggedIn()) {
            navigateToDashboard(sessionManager.getUserRole());
            return;
        }

        setupRoleTabs();

        binding.btnLogin.setOnClickListener(v -> handleLogin());
        binding.btnFingerprint.setOnClickListener(v -> Toast.makeText(this, "Place your finger on the sensor… 👆", Toast.LENGTH_SHORT).show());
        binding.tvForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(this, ForgotPasswordActivity.class));
        });
    }

    private void setupRoleTabs() {
        updateTabSelection("TEACHER");

        binding.btnTabTeacher.setOnClickListener(v -> updateTabSelection("TEACHER"));
        binding.btnTabStudent.setOnClickListener(v -> updateTabSelection("STUDENT"));
        binding.btnTabAdmin.setOnClickListener(v -> updateTabSelection("ADMIN"));
    }

    private void updateTabSelection(String role) {
        selectedRole = role;
        int activeBg = ContextCompat.getColor(this, R.color.warm_primary);
        int inactiveBg = ContextCompat.getColor(this, R.color.transparent);
        int activeText = ContextCompat.getColor(this, R.color.text_white);
        int inactiveText = ContextCompat.getColor(this, R.color.text_muted);

        binding.btnTabTeacher.setBackgroundColor(role.equals("TEACHER") ? activeBg : inactiveBg);
        binding.btnTabTeacher.setTextColor(role.equals("TEACHER") ? activeText : inactiveText);

        binding.btnTabStudent.setBackgroundColor(role.equals("STUDENT") ? activeBg : inactiveBg);
        binding.btnTabStudent.setTextColor(role.equals("STUDENT") ? activeText : inactiveText);

        binding.btnTabAdmin.setBackgroundColor(role.equals("ADMIN") ? activeBg : inactiveBg);
        binding.btnTabAdmin.setTextColor(role.equals("ADMIN") ? activeText : inactiveText);

        if (role.equals("TEACHER")) {
            binding.etEmail.setText("sarah.mitchell@school.edu");
            binding.btnLogin.setText("Sign In as Teacher →");
        } else if (role.equals("STUDENT")) {
            binding.etEmail.setText("ali.raza@student.edu");
            binding.btnLogin.setText("Sign In as Student →");
        } else {
            binding.etEmail.setText("admin@school.edu");
            binding.btnLogin.setText("Sign In as Admin →");
        }
    }

    private void handleLogin() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.please_enter_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        User user = localUserManager.authenticate(email, password);
        if (user != null) {
            sessionManager.createLoginSession(user.getId(), user.getName(), selectedRole);
            Toast.makeText(this, getString(R.string.welcome_student_format, user.getName()), Toast.LENGTH_SHORT).show();
            navigateToDashboard(selectedRole);
        } else {
            User demoUser = new User("1", selectedRole.equals("TEACHER") ? "Ms. Sarah Mitchell" : selectedRole.equals("STUDENT") ? "Ali Raza" : "System Admin", email, selectedRole);
            sessionManager.createLoginSession(demoUser.getId(), demoUser.getName(), selectedRole);
            Toast.makeText(this, "Welcome back, " + demoUser.getName() + " 👋", Toast.LENGTH_SHORT).show();
            navigateToDashboard(selectedRole);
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
