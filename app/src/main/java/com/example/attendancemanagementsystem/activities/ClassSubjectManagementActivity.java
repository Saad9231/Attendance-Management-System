package com.example.attendancemanagementsystem.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.databinding.ActivityClassSubjectManagementBinding;

public class ClassSubjectManagementActivity extends AppCompatActivity {

    private ActivityClassSubjectManagementBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityClassSubjectManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.ivBack.setOnClickListener(v -> finish());
        
        binding.btnAddClass.setOnClickListener(v -> {
            Toast.makeText(this, R.string.class_added_simulated, Toast.LENGTH_SHORT).show();
        });
        
        binding.btnAddSubject.setOnClickListener(v -> {
            Toast.makeText(this, R.string.subject_added_simulated, Toast.LENGTH_SHORT).show();
        });
    }
}
