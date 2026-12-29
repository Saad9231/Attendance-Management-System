package com.example.attendancemanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.databinding.ActivityVerifyAttendanceBinding;
import com.example.attendancemanagementsystem.models.Attendance;
import com.example.attendancemanagementsystem.network.RetrofitClient;
import com.example.attendancemanagementsystem.network.SupabaseApiService;
import com.example.attendancemanagementsystem.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VerifyAttendanceActivity extends AppCompatActivity {

    private ActivityVerifyAttendanceBinding binding;
    private SessionManager sessionManager;
    private SupabaseApiService apiService;
    private String sessionId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVerifyAttendanceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        apiService = RetrofitClient.getClient().create(SupabaseApiService.class);

        sessionId = getIntent().getStringExtra("session_id");
        
        binding.tvName.setText(sessionManager.getUserName());
        binding.tvRoll.setText(R.string.verify_details_prompt);

        binding.btnSubmitAttendance.setOnClickListener(v -> {
            // Start Face Verification first
            Intent intent = new Intent(this, FaceVerificationActivity.class);
            startActivityForResult(intent, 100);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK) {
            submitAttendance();
        }
    }

    private void submitAttendance() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSubmitAttendance.setEnabled(false);

        Attendance attendance = new Attendance();
        attendance.setId(UUID.randomUUID().toString());
        attendance.setSessionId(sessionId);
        attendance.setStudentId(sessionManager.getUserId());
        attendance.setStatus("PRESENT");
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        attendance.setMarkedAt(sdf.format(new Date()));

        apiService.markAttendance(attendance).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(VerifyAttendanceActivity.this, R.string.attendance_marked_success, Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    binding.btnSubmitAttendance.setEnabled(true);
                    Toast.makeText(VerifyAttendanceActivity.this, getString(R.string.failed_format, response.message()), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnSubmitAttendance.setEnabled(true);
                Toast.makeText(VerifyAttendanceActivity.this, getString(R.string.error_format, t.getMessage()), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
