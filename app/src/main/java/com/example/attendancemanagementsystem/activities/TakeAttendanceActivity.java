package com.example.attendancemanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.databinding.ActivityTakeAttendanceBinding;
import com.example.attendancemanagementsystem.models.AttendanceSession;
import com.example.attendancemanagementsystem.models.ClassModel;
import com.example.attendancemanagementsystem.models.Subject;
import com.example.attendancemanagementsystem.network.RetrofitClient;
import com.example.attendancemanagementsystem.network.SupabaseApiService;
import com.example.attendancemanagementsystem.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TakeAttendanceActivity extends AppCompatActivity {

    private ActivityTakeAttendanceBinding binding;
    private SupabaseApiService apiService;
    private SessionManager sessionManager;
    
    private List<ClassModel> classes = new ArrayList<>();
    private List<Subject> subjects = new ArrayList<>();
    
    private ClassModel selectedClass;
    private Subject selectedSubject;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTakeAttendanceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        apiService = RetrofitClient.getClient().create(SupabaseApiService.class);
        sessionManager = new SessionManager(this);

        binding.ivBack.setOnClickListener(v -> finish());
        
        loadClasses();
        
        binding.spinnerClass.setOnItemClickListener((parent, view, position, id) -> {
            selectedClass = classes.get(position);
            loadSubjects(selectedClass.getId());
        });
        
        binding.spinnerSubject.setOnItemClickListener((parent, view, position, id) -> {
            selectedSubject = subjects.get(position);
        });

        binding.btnStartSession.setOnClickListener(v -> startAttendanceSession());
    }

    private void loadClasses() {
        apiService.getClasses().enqueue(new Callback<List<ClassModel>>() {
            @Override
            public void onResponse(Call<List<ClassModel>> call, Response<List<ClassModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    classes = response.body();
                    ArrayAdapter<ClassModel> adapter = new ArrayAdapter<>(TakeAttendanceActivity.this,
                            android.R.layout.simple_dropdown_item_1line, classes);
                    binding.spinnerClass.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<ClassModel>> call, Throwable t) {
                Toast.makeText(TakeAttendanceActivity.this, R.string.failed_to_load_classes, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadSubjects(String classId) {
        apiService.getSubjects(classId).enqueue(new Callback<List<Subject>>() {
            @Override
            public void onResponse(Call<List<Subject>> call, Response<List<Subject>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    subjects = response.body();
                    ArrayAdapter<Subject> adapter = new ArrayAdapter<>(TakeAttendanceActivity.this,
                            android.R.layout.simple_dropdown_item_1line, subjects);
                    binding.spinnerSubject.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<Subject>> call, Throwable t) {
                Toast.makeText(TakeAttendanceActivity.this, R.string.failed_to_load_subjects, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startAttendanceSession() {
        if (selectedClass == null || selectedSubject == null) {
            Toast.makeText(this, R.string.please_select_class_subject, Toast.LENGTH_SHORT).show();
            return;
        }

        String durationStr = binding.etDuration.getText().toString();
        int durationMinutes = durationStr.isEmpty() ? 10 : Integer.parseInt(durationStr);

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnStartSession.setEnabled(false);

        AttendanceSession session = new AttendanceSession();
        session.setId(UUID.randomUUID().toString());
        session.setClassId(selectedClass.getId());
        session.setSubjectId(selectedSubject.getId());
        session.setTeacherId(sessionManager.getUserId());
        session.setQrToken(UUID.randomUUID().toString());
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        long now = System.currentTimeMillis();
        session.setStartedAt(sdf.format(new Date(now)));
        session.setExpiresAt(sdf.format(new Date(now + (durationMinutes * 60 * 1000))));
        session.setStatus("ACTIVE");

        apiService.createSession(session).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Intent intent = new Intent(TakeAttendanceActivity.this, QrDisplayActivity.class);
                    intent.putExtra("session_id", session.getId());
                    intent.putExtra("qr_token", session.getQrToken());
                    intent.putExtra("class_name", selectedClass.getName());
                    intent.putExtra("subject_name", selectedSubject.getName());
                    intent.putExtra("expires_at", session.getExpiresAt());
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(TakeAttendanceActivity.this, R.string.failed_to_start_session, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnStartSession.setEnabled(true);
                Toast.makeText(TakeAttendanceActivity.this, getString(R.string.error_format, t.getMessage()), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
