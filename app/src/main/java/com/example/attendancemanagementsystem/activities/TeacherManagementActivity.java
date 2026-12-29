package com.example.attendancemanagementsystem.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.adapters.TeacherAdapter;
import com.example.attendancemanagementsystem.databinding.ActivityTeacherManagementBinding;
import com.example.attendancemanagementsystem.network.RetrofitClient;
import com.example.attendancemanagementsystem.network.SupabaseApiService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherManagementActivity extends AppCompatActivity {

    private ActivityTeacherManagementBinding binding;
    private SupabaseApiService apiService;
    private TeacherAdapter adapter;
    private List<Map<String, Object>> teacherList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTeacherManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        apiService = RetrofitClient.getClient().create(SupabaseApiService.class);

        binding.ivBack.setOnClickListener(v -> finish());
        
        setupRecyclerView();
        loadTeachers();
    }

    private void setupRecyclerView() {
        adapter = new TeacherAdapter(teacherList);
        binding.rvTeachers.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTeachers.setAdapter(adapter);
    }

    private void loadTeachers() {
        apiService.getAllTeachers().enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    teacherList = response.body();
                    adapter.updateList(teacherList);
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                Toast.makeText(TeacherManagementActivity.this, R.string.error_loading_teachers, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
