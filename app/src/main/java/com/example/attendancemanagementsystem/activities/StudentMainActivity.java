package com.example.attendancemanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.adapters.AttendanceAdapter;
import com.example.attendancemanagementsystem.databinding.ActivityStudentMainBinding;
import com.example.attendancemanagementsystem.models.Attendance;
import com.example.attendancemanagementsystem.network.RetrofitClient;
import com.example.attendancemanagementsystem.network.SupabaseApiService;
import com.example.attendancemanagementsystem.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentMainActivity extends AppCompatActivity {

    private ActivityStudentMainBinding binding;
    private SessionManager sessionManager;
    private SupabaseApiService apiService;
    private AttendanceAdapter adapter;
    private List<Attendance> attendanceList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        apiService = RetrofitClient.getClient().create(SupabaseApiService.class);
        
        setupHeader();
        
        adapter = new AttendanceAdapter(attendanceList);
        binding.rvAttendance.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAttendance.setAdapter(adapter);
        
        loadRecentAttendance();
        
        binding.btnScanQr.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentScanActivity.class));
        });

        binding.tvRollNumber.setOnClickListener(v -> {
            startActivity(new Intent(this, AttendanceHistoryActivity.class));
        });

        binding.ivLogout.setOnClickListener(v -> {
            sessionManager.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void loadRecentAttendance() {
        apiService.getAttendanceByStudent(sessionManager.getUserId()).enqueue(new Callback<List<Attendance>>() {
            @Override
            public void onResponse(Call<List<Attendance>> call, Response<List<Attendance>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    attendanceList = response.body();
                    adapter.updateList(attendanceList);
                }
            }

            @Override
            public void onFailure(Call<List<Attendance>> call, Throwable t) {
                Toast.makeText(StudentMainActivity.this, R.string.error_loading_attendance, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupHeader() {
        String name = sessionManager.getUserName();
        binding.tvStudentName.setText(getString(R.string.welcome_student_format, name != null ? name : getString(R.string.student)));
        binding.tvRollNumber.setText(R.string.view_complete_attendance_history);
    }
}
