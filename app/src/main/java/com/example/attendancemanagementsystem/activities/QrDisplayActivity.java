package com.example.attendancemanagementsystem.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.databinding.ActivityQrDisplayBinding;
import com.example.attendancemanagementsystem.models.Attendance;
import com.example.attendancemanagementsystem.network.RetrofitClient;
import com.example.attendancemanagementsystem.network.SupabaseApiService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QrDisplayActivity extends AppCompatActivity {

    private ActivityQrDisplayBinding binding;
    private SupabaseApiService apiService;
    private String sessionId;
    private String qrToken;
    private String expiresAt;

    private Handler handler = new Handler();
    private Runnable attendancePoller;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQrDisplayBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        apiService = RetrofitClient.getClient().create(SupabaseApiService.class);

        sessionId = getIntent().getStringExtra("session_id");
        qrToken = getIntent().getStringExtra("qr_token");
        expiresAt = getIntent().getStringExtra("expires_at");
        String className = getIntent().getStringExtra("class_name");
        String subjectName = getIntent().getStringExtra("subject_name");

        binding.tvClass.setText(className);
        binding.tvSubject.setText(subjectName);

        generateQrCode(qrToken);
        startTimer();
        startPollingAttendance();

        binding.btnViewAttendance.setOnClickListener(v -> {
            Intent intent = new Intent(this, AttendanceHistoryActivity.class);
            intent.putExtra("session_id", sessionId);
            startActivity(intent);
        });

        binding.btnEndSession.setOnClickListener(v -> endSession());
    }

    private void generateQrCode(String token) {
        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(token, BarcodeFormat.QR_CODE, 512, 512);
            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
                }
            }
            binding.ivQrCode.setImageBitmap(bitmap);
        } catch (WriterException e) {
            e.printStackTrace();
        }
    }

    private void startTimer() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
            Date expiryDate = sdf.parse(expiresAt);
            long currentTime = System.currentTimeMillis();
            long diff = expiryDate.getTime() - currentTime;

            if (diff > 0) {
                new CountDownTimer(diff, 1000) {
                    public void onTick(long millisUntilFinished) {
                        long minutes = (millisUntilFinished / 1000) / 60;
                        long seconds = (millisUntilFinished / 1000) % 60;
                        binding.tvTimer.setText(getString(R.string.timer_remaining_format, minutes, seconds));
                    }

                    public void onFinish() {
                        binding.tvTimer.setText(R.string.session_expired);
                        endSession();
                    }
                }.start();
            } else {
                binding.tvTimer.setText(R.string.session_expired);
                endSession();
            }
        } catch (Exception e) {
            e.printStackTrace();
            binding.tvTimer.setText(R.string.time_unknown);
        }
    }

    private void startPollingAttendance() {
        attendancePoller = new Runnable() {
            @Override
            public void run() {
                fetchAttendanceCount();
                handler.postDelayed(this, 3000);
            }
        };
        handler.post(attendancePoller);
    }

    private void fetchAttendanceCount() {
        apiService.getAttendanceForSession(sessionId).enqueue(new Callback<List<Attendance>>() {
            @Override
            public void onResponse(Call<List<Attendance>> call, Response<List<Attendance>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    binding.tvPresentCount.setText(getString(R.string.present_count_format, response.body().size()));
                }
            }

            @Override
            public void onFailure(Call<List<Attendance>> call, Throwable t) {}
        });
    }

    private void endSession() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "CLOSED");
        apiService.updateSessionStatus(sessionId, status).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                handler.removeCallbacks(attendancePoller);
                finish();
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                finish();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(attendancePoller);
    }
}
