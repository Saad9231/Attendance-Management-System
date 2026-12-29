package com.example.attendancemanagementsystem.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.adapters.AttendanceAdapter;
import com.example.attendancemanagementsystem.databinding.ActivityAttendanceHistoryBinding;
import com.example.attendancemanagementsystem.models.Attendance;
import com.example.attendancemanagementsystem.network.RetrofitClient;
import com.example.attendancemanagementsystem.network.SupabaseApiService;
import com.example.attendancemanagementsystem.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AttendanceHistoryActivity extends AppCompatActivity {

    private ActivityAttendanceHistoryBinding binding;
    private AttendanceAdapter adapter;
    private List<Attendance> attendanceList = new ArrayList<>();
    private SupabaseApiService apiService;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAttendanceHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        apiService = RetrofitClient.getClient().create(SupabaseApiService.class);
        sessionManager = new SessionManager(this);

        binding.ivBack.setOnClickListener(v -> finish());
        
        setupRecyclerView();
        loadHistory();
    }

    private void setupRecyclerView() {
        adapter = new AttendanceAdapter(attendanceList);
        binding.rvAttendance.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAttendance.setAdapter(adapter);
    }

    private void loadHistory() {
        String sessionId = getIntent().getStringExtra("session_id");
        if (sessionId != null) {
            apiService.getAttendanceBySession(sessionId).enqueue(new Callback<List<Attendance>>() {
                @Override
                public void onResponse(Call<List<Attendance>> call, Response<List<Attendance>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        attendanceList = response.body();
                        adapter.updateList(attendanceList);
                    }
                }

                @Override
                public void onFailure(Call<List<Attendance>> call, Throwable t) {
                    Toast.makeText(AttendanceHistoryActivity.this, R.string.error_loading_attendance, Toast.LENGTH_SHORT).show();
                }
            });
            return;
        }

        String studentId = sessionManager.getUserId();
        // For students, fetch their own attendance. For teachers, it might be different.
        apiService.getAttendanceByStudent(studentId).enqueue(new Callback<List<Attendance>>() {
            @Override
            public void onResponse(Call<List<Attendance>> call, Response<List<Attendance>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    attendanceList = response.body();
                    adapter.updateList(attendanceList);
                }
            }

            @Override
            public void onFailure(Call<List<Attendance>> call, Throwable t) {
                Toast.makeText(AttendanceHistoryActivity.this, R.string.error_loading_history, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
