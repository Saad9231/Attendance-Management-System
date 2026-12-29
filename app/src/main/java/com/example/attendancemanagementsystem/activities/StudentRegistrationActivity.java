package com.example.attendancemanagementsystem.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.databinding.ActivityStudentRegistrationBinding;
import com.example.attendancemanagementsystem.models.ClassModel;
import com.example.attendancemanagementsystem.models.Student;
import com.example.attendancemanagementsystem.network.RetrofitClient;
import com.example.attendancemanagementsystem.network.SupabaseApiService;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentRegistrationActivity extends AppCompatActivity {

    private ActivityStudentRegistrationBinding binding;
    private SupabaseApiService apiService;
    private List<ClassModel> classes = new ArrayList<>();
    private ClassModel selectedClass;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentRegistrationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        apiService = RetrofitClient.getClient().create(SupabaseApiService.class);

        binding.ivBack.setOnClickListener(v -> finish());
        
        loadClasses();
        
        binding.spinnerClass.setOnItemClickListener((parent, view, position, id) -> {
            selectedClass = classes.get(position);
        });

        binding.btnRegister.setOnClickListener(v -> registerStudent());
    }

    private void loadClasses() {
        apiService.getClasses().enqueue(new Callback<List<ClassModel>>() {
            @Override
            public void onResponse(Call<List<ClassModel>> call, Response<List<ClassModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    classes = response.body();
                    ArrayAdapter<ClassModel> adapter = new ArrayAdapter<>(StudentRegistrationActivity.this,
                            android.R.layout.simple_dropdown_item_1line, classes);
                    binding.spinnerClass.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<ClassModel>> call, Throwable t) {
                Toast.makeText(StudentRegistrationActivity.this, R.string.failed_to_load_classes, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void registerStudent() {
        String name = binding.etName.getText().toString().trim();
        String rollNumber = binding.etRollNumber.getText().toString().trim();
        String section = binding.etSection.getText().toString().trim();

        if (name.isEmpty() || rollNumber.isEmpty() || selectedClass == null || section.isEmpty()) {
            Toast.makeText(this, R.string.please_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        Student student = new Student();
        student.setId(UUID.randomUUID().toString());
        student.setName(name);
        student.setRollNumber(rollNumber);
        student.setClassId(selectedClass.getId());
        student.setSection(section);
        student.setStatus("ACTIVE");

        apiService.addStudent(student).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(StudentRegistrationActivity.this, R.string.student_registered_success, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(StudentRegistrationActivity.this, R.string.registration_failed, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(StudentRegistrationActivity.this, getString(R.string.error_format, t.getMessage()), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
