package com.example.attendancemanagementsystem.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.databinding.ActivityStudentScanBinding;
import com.example.attendancemanagementsystem.models.AttendanceSession;
import com.example.attendancemanagementsystem.network.RetrofitClient;
import com.example.attendancemanagementsystem.network.SupabaseApiService;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.PlanarYUVLuminanceSource;
import com.google.zxing.Result;
import com.google.zxing.common.HybridBinarizer;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentScanActivity extends AppCompatActivity {

    private ActivityStudentScanBinding binding;
    private ExecutorService cameraExecutor;
    private SupabaseApiService apiService;
    private boolean isScanning = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentScanBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        apiService = RetrofitClient.getClient().create(SupabaseApiService.class);
        cameraExecutor = Executors.newSingleThreadExecutor();

        binding.ivBack.setOnClickListener(v -> finish());

        if (allPermissionsGranted()) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, 10);
        }
    }

    private boolean allPermissionsGranted() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(binding.previewView.getSurfaceProvider());

                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                imageAnalysis.setAnalyzer(cameraExecutor, imageProxy -> {
                    if (isScanning) {
                        ByteBuffer buffer = imageProxy.getPlanes()[0].getBuffer();
                        byte[] data = new byte[buffer.remaining()];
                        buffer.get(data);
                        
                        PlanarYUVLuminanceSource source = new PlanarYUVLuminanceSource(
                                data, imageProxy.getWidth(), imageProxy.getHeight(),
                                0, 0, imageProxy.getWidth(), imageProxy.getHeight(), false);
                        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
                        
                        try {
                            Result result = new MultiFormatReader().decode(bitmap);
                            runOnUiThread(() -> handleQrResult(result.getText()));
                        } catch (NotFoundException e) {
                            // No QR found
                        }
                    }
                    imageProxy.close();
                });

                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);

            } catch (ExecutionException | InterruptedException e) {
                e.printStackTrace();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void handleQrResult(String token) {
        isScanning = false;
        Toast.makeText(this, getString(R.string.qr_scanned_format, token), Toast.LENGTH_SHORT).show();
        
        apiService.getSessionByToken(token).enqueue(new Callback<List<AttendanceSession>>() {
            @Override
            public void onResponse(Call<List<AttendanceSession>> call, Response<List<AttendanceSession>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    AttendanceSession session = response.body().get(0);
                    if ("ACTIVE".equals(session.getStatus())) {
                        Intent intent = new Intent(StudentScanActivity.this, VerifyAttendanceActivity.class);
                        intent.putExtra("session_id", session.getId());
                        intent.putExtra("class_id", session.getClassId());
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(StudentScanActivity.this, R.string.session_not_active, Toast.LENGTH_SHORT).show();
                        isScanning = true;
                    }
                } else {
                    Toast.makeText(StudentScanActivity.this, R.string.invalid_qr_code, Toast.LENGTH_SHORT).show();
                    isScanning = true;
                }
            }

            @Override
            public void onFailure(Call<List<AttendanceSession>> call, Throwable t) {
                Toast.makeText(StudentScanActivity.this, R.string.network_error, Toast.LENGTH_SHORT).show();
                isScanning = true;
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
    }
}
