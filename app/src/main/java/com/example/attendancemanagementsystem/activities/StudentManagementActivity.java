package com.example.attendancemanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.adapters.StudentAdapter;
import com.example.attendancemanagementsystem.databinding.ActivityStudentManagementBinding;
import com.example.attendancemanagementsystem.models.Student;
import com.example.attendancemanagementsystem.network.RetrofitClient;
import com.example.attendancemanagementsystem.network.SupabaseApiService;
import com.example.attendancemanagementsystem.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentManagementActivity extends AppCompatActivity {

    private ActivityStudentManagementBinding binding;
    private StudentAdapter adapter;
    private List<Student> studentList = new ArrayList<>();
    private SupabaseApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        apiService = RetrofitClient.getClient().create(SupabaseApiService.class);

        binding.ivBack.setOnClickListener(v -> finish());
        
        setupRecyclerView();
        loadStudents();
        setupSearch();

        registerForContextMenu(binding.rvStudents);

        binding.fabAddStudent.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentRegistrationActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudents();
    }

    private void setupRecyclerView() {
        adapter = new StudentAdapter(studentList, student -> {
            showPopupMenu(binding.getRoot(), student);
        });
        binding.rvStudents.setLayoutManager(new LinearLayoutManager(this));
        binding.rvStudents.setAdapter(adapter);
    }

    private void showPopupMenu(View view, Student student) {
        PopupMenu popupMenu = new PopupMenu(this, view);
        popupMenu.getMenuInflater().inflate(R.menu.popup_menu, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_view) {
                Toast.makeText(this, "Viewing profile: " + student.getName(), Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.popup_edit) {
                Toast.makeText(this, "Editing: " + student.getName(), Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.popup_delete) {
                Toast.makeText(this, "Removed: " + student.getName(), Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });
        popupMenu.show();
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.context_menu, menu);
        menu.setHeaderTitle("Student Options");
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.ctx_edit) {
            Toast.makeText(this, "Context: Edit Record selected", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.ctx_delete) {
            Toast.makeText(this, "Context: Delete Record selected", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.ctx_details) {
            Toast.makeText(this, "Context: View Details selected", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_refresh) {
            loadStudents();
            Toast.makeText(this, "Students reloaded", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_settings) {
            Toast.makeText(this, "Settings", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_about) {
            Toast.makeText(this, "Student Management Module", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_logout) {
            sessionLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void sessionLogout() {
        new SessionManager(this).logout();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void loadStudents() {
        apiService.getAllStudents().enqueue(new Callback<List<Student>>() {
            @Override
            public void onResponse(Call<List<Student>> call, Response<List<Student>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    studentList = response.body();
                    updateUI(studentList);
                } else {
                    loadMockStudents();
                }
            }

            @Override
            public void onFailure(Call<List<Student>> call, Throwable t) {
                loadMockStudents();
            }
        });
    }

    private void loadMockStudents() {
        studentList = new ArrayList<>();
        Student s1 = new Student();
        s1.setId("1"); s1.setName("Ali Raza"); s1.setRollNumber("07"); s1.setClassId("CS-301"); s1.setSection("3A"); s1.setStatus("ACTIVE");
        studentList.add(s1);

        Student s2 = new Student();
        s2.setId("2"); s2.setName("Ayesha Khan"); s2.setRollNumber("03"); s2.setClassId("CS-301"); s2.setSection("3A"); s2.setStatus("ACTIVE");
        studentList.add(s2);

        Student s3 = new Student();
        s3.setId("3"); s3.setName("Bilal Ahmed"); s3.setRollNumber("11"); s3.setClassId("CS-301"); s3.setSection("3A"); s3.setStatus("ACTIVE");
        studentList.add(s3);

        Student s4 = new Student();
        s4.setId("4"); s4.setName("Fatima Noor"); s4.setRollNumber("05"); s4.setClassId("CS-301"); s4.setSection("3A"); s4.setStatus("ACTIVE");
        studentList.add(s4);

        updateUI(studentList);
    }

    private void updateUI(List<Student> list) {
        adapter.updateList(list);
        if (list.isEmpty()) {
            binding.rvStudents.setVisibility(View.GONE);
            binding.layoutEmpty.setVisibility(View.VISIBLE);
        } else {
            binding.rvStudents.setVisibility(View.VISIBLE);
            binding.layoutEmpty.setVisibility(View.GONE);
        }
    }

    private void setupSearch() {
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });
    }

    private void filter(String text) {
        List<Student> filteredList = new ArrayList<>();
        for (Student item : studentList) {
            if (item.getName().toLowerCase(Locale.ROOT).contains(text.toLowerCase(Locale.ROOT)) || 
                item.getRollNumber().toLowerCase(Locale.ROOT).contains(text.toLowerCase(Locale.ROOT))) {
                filteredList.add(item);
            }
        }
        updateUI(filteredList);
    }
}
