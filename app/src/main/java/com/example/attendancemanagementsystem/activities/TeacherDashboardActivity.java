package com.example.attendancemanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.GravityCompat;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.databinding.ActivityTeacherDashboardBinding;
import com.example.attendancemanagementsystem.utils.SessionManager;
import com.google.android.material.tabs.TabLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TeacherDashboardActivity extends AppCompatActivity {

    private ActivityTeacherDashboardBinding binding;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTeacherDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);

        setupHeader();
        setupNavigationDrawer();
        setupTabNavigation();
        setupBottomNavigation();

        binding.btnTakeAttendance.setOnClickListener(v -> {
            startActivity(new Intent(this, TakeAttendanceActivity.class));
        });

        binding.btnViewStudents.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentManagementActivity.class));
        });

        binding.btnViewReports.setOnClickListener(v -> {
            startActivity(new Intent(this, ReportsActivity.class));
        });

        binding.ivLogout.setOnClickListener(v -> performLogout());
    }

    private void setupHeader() {
        String name = sessionManager.getUserName();
        binding.tvWelcome.setText(getString(R.string.welcome_teacher_format, name != null ? name : getString(R.string.teacher)));

        String date = new SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault()).format(new Date());
        binding.tvDate.setText(date);
    }

    private void setupNavigationDrawer() {
        binding.navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                Toast.makeText(this, "Already on Dashboard", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.nav_attendance) {
                startActivity(new Intent(this, AttendanceHistoryActivity.class));
            } else if (id == R.id.nav_management) {
                startActivity(new Intent(this, StudentManagementActivity.class));
            } else if (id == R.id.nav_reports) {
                startActivity(new Intent(this, ReportsActivity.class));
            } else if (id == R.id.nav_settings) {
                Toast.makeText(this, "Settings opened", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.nav_logout) {
                performLogout();
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void setupTabNavigation() {
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0:
                        Toast.makeText(TeacherDashboardActivity.this, "Dashboard View", Toast.LENGTH_SHORT).show();
                        break;
                    case 1:
                        startActivity(new Intent(TeacherDashboardActivity.this, TakeAttendanceActivity.class));
                        break;
                    case 2:
                        startActivity(new Intent(TeacherDashboardActivity.this, ReportsActivity.class));
                        break;
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupBottomNavigation() {
        if (binding.bottomNav != null) {
            binding.bottomNav.navHome.setOnClickListener(v -> Toast.makeText(this, "Home / Dashboard", Toast.LENGTH_SHORT).show());
            binding.bottomNav.navClasses.setOnClickListener(v -> startActivity(new Intent(this, StudentManagementActivity.class)));
            binding.bottomNav.navFabMark.setOnClickListener(v -> startActivity(new Intent(this, TakeAttendanceActivity.class)));
            binding.bottomNav.navReports.setOnClickListener(v -> startActivity(new Intent(this, ReportsActivity.class)));
            binding.bottomNav.navProfile.setOnClickListener(v -> Toast.makeText(this, "Profile & Settings", Toast.LENGTH_SHORT).show());
        }
    }

    private void performLogout() {
        sessionManager.logout();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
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
            Toast.makeText(this, "Data refreshed successfully", Toast.LENGTH_SHORT).show();
            setupHeader();
            return true;
        } else if (id == R.id.action_settings) {
            Toast.makeText(this, "Settings selected", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_toggle_theme) {
            boolean isDark = !sessionManager.isDarkMode();
            sessionManager.setDarkMode(isDark);
            if (isDark) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                Toast.makeText(this, "Dark Mode Enabled 🌙", Toast.LENGTH_SHORT).show();
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                Toast.makeText(this, "Light Mode Enabled ☀️", Toast.LENGTH_SHORT).show();
            }
            recreate();
            return true;
        } else if (id == R.id.action_about) {
            Toast.makeText(this, "Attendance Pro v3.0 (Assignment 3)", Toast.LENGTH_LONG).show();
            return true;
        } else if (id == R.id.action_logout) {
            performLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
