package com.example.attendancemanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.databinding.ActivityAdminDashboardBinding;
import com.example.attendancemanagementsystem.utils.SessionManager;

public class AdminDashboardActivity extends AppCompatActivity {
    private ActivityAdminDashboardBinding binding;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        sessionManager = new SessionManager(this);

        binding.tvAdminName.setText(getString(R.string.admin_name_format, sessionManager.getUserName()));
        
        binding.btnManageTeachers.setOnClickListener(v -> {
            startActivity(new Intent(this, TeacherManagementActivity.class));
        });

        binding.btnManageStudents.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentManagementActivity.class));
        });

        binding.btnManageClasses.setOnClickListener(v -> {
            startActivity(new Intent(this, ClassSubjectManagementActivity.class));
        });

        binding.btnManageSubjects.setOnClickListener(v -> {
            startActivity(new Intent(this, ClassSubjectManagementActivity.class));
        });
        
        binding.btnReports.setOnClickListener(v -> {
            startActivity(new Intent(this, ReportsActivity.class));
        });

        binding.btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
