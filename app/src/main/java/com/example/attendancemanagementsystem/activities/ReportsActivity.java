package com.example.attendancemanagementsystem.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.databinding.ActivityReportsBinding;

public class ReportsActivity extends AppCompatActivity {

    private ActivityReportsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReportsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.ivBack.setOnClickListener(v -> finish());
        
        binding.btnExportReport.setOnClickListener(v -> {
            Toast.makeText(this, R.string.exporting_pdf, Toast.LENGTH_SHORT).show();
        });
        
        // In a real app, you would fetch these stats from the database
        // and update the UI accordingly.
    }
}
