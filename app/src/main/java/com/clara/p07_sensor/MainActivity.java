package com.clara.p07_sensor;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.util.Locale;

/**
 * Accelerometer Dashboard
 * 
 * Aplikasi Android Native Java untuk membaca data Accelerometer (TYPE_ACCELEROMETER) secara real-time:
 * 1. Membaca percepatan Sumbu X, Sumbu Y, dan Sumbu Z dalam satuan m/s².
 * 2. Menghitung percepatan total: a = sqrt(x² + y² + z²).
 * 3. Mencatat puncak percepatan maksimum.
 * 4. Mendeteksi guncangan (Shake Detection) berdasarkan perubahan percepatan bersih.
 * 5. Fitur Reset Statistik untuk mengembalikan data ke kondisi awal.
 */
public class MainActivity extends AppCompatActivity implements SensorEventListener {

    // === KONSTANTA KONFIGURASI SENSOR ===
    // Threshold guncangan dalam m/s² (percepatan bersih di atas gravitasi bumi 9.81 m/s²)
    private static final float SHAKE_THRESHOLD = 12.0f;
    private static final long SHAKE_COOLDOWN_MS = 1500; // Jeda antardeteksi guncangan (1.5 detik)

    // KEY STATE SAVING
    private static final String KEY_PEAK_ACCEL = "key_peak_accel";
    private static final String KEY_SHAKE_COUNT = "key_shake_count";

    // === SENSOR MANAGER & ACCELEROMETER SENSOR ===
    private SensorManager sensorManager;
    private Sensor accelerometerSensor;

    // Status Ketersediaan Sensor
    private boolean isAccelAvailable = false;

    // State Variables
    private float peakAcceleration = 0.0f;
    private int shakeCount = 0;
    private long lastShakeTime = 0;

    // Handler untuk reset tampilan status guncangan secara temporer
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable resetShakeRunnable;

    // === VIEWS ===
    private TextView tvSummaryStatus;
    private Chip chipShakeStatus;

    private TextView tvAccelStatusBadge;
    private TextView tvAccelX, tvAccelY, tvAccelZ;
    private TextView tvAccelTotal, tvAccelMax, tvShakeCount;

    private MaterialButton btnResetDashboard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Restore saved instance state
        if (savedInstanceState != null) {
            peakAcceleration = savedInstanceState.getFloat(KEY_PEAK_ACCEL, 0.0f);
            shakeCount = savedInstanceState.getInt(KEY_SHAKE_COUNT, 0);
        }

        initViews();
        initSensor();
        setupListeners();
    }

    /**
     * Inisialisasi komponen UI dari activity_main.xml
     */
    private void initViews() {
        tvSummaryStatus = findViewById(R.id.tvSummaryStatus);
        chipShakeStatus = findViewById(R.id.chipShakeStatus);

        tvAccelStatusBadge = findViewById(R.id.tvAccelStatusBadge);
        tvAccelX = findViewById(R.id.tvAccelX);
        tvAccelY = findViewById(R.id.tvAccelY);
        tvAccelZ = findViewById(R.id.tvAccelZ);
        tvAccelTotal = findViewById(R.id.tvAccelTotal);
        tvAccelMax = findViewById(R.id.tvAccelMax);
        tvShakeCount = findViewById(R.id.tvShakeCount);

        btnResetDashboard = findViewById(R.id.btnResetDashboard);

        updateAccelStatsUI();
    }

    /**
     * Inisialisasi SensorManager dan periksa ketersediaan Accelerometer
     */
    private void initSensor() {
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        if (sensorManager != null) {
            accelerometerSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accelerometerSensor != null) {
                isAccelAvailable = true;
                updateBadgeStatus(tvAccelStatusBadge, true);
                tvSummaryStatus.setText(R.string.status_sensor_active);
            } else {
                isAccelAvailable = false;
                updateBadgeStatus(tvAccelStatusBadge, false);
                tvSummaryStatus.setText(R.string.status_sensor_inactive);
            }
        }
    }

    /**
     * Setup tombol Reset Statistik
     */
    private void setupListeners() {
        btnResetDashboard.setOnClickListener(v -> resetDashboardStatistics());
    }

    /**
     * Pendaftaran listener accelerometer pada onResume()
     */
    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null && isAccelAvailable && accelerometerSensor != null) {
            sensorManager.registerListener(this, accelerometerSensor, SensorManager.SENSOR_DELAY_UI);
        }
    }

    /**
     * Pelepasan listener accelerometer pada onPause() agar menghemat baterai
     */
    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    // === SENSOR EVENT HANDLERS ===

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event == null || event.sensor == null) return;

        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            processAccelerometerData(event.values);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Tidak digunakan
    }

    /**
     * Memproses data sumbu X, Y, Z dari Accelerometer.
     * Rumus percepatan total: a_total = sqrt(x² + y² + z²)
     * Rumus percepatan bersih: a_net = |a_total - GRAVITY_EARTH|
     */
    private void processAccelerometerData(float[] values) {
        float x = values[0];
        float y = values[1];
        float z = values[2];

        // 1. Hitung Percepatan Total
        float totalAccel = (float) Math.sqrt(x * x + y * y + z * z);

        // Update puncak maksimum percepatan
        if (totalAccel > peakAcceleration) {
            peakAcceleration = totalAccel;
        }

        // Update UI sumbu X, Y, Z, Total, dan Puncak Maksimum
        tvAccelX.setText(String.format(Locale.getDefault(), "%.2f m/s²", x));
        tvAccelY.setText(String.format(Locale.getDefault(), "%.2f m/s²", y));
        tvAccelZ.setText(String.format(Locale.getDefault(), "%.2f m/s²", z));
        tvAccelTotal.setText(String.format(Locale.getDefault(), "%.2f m/s²", totalAccel));
        tvAccelMax.setText(String.format(Locale.getDefault(), getString(R.string.accel_max), peakAcceleration));

        // 2. Deteksi Guncangan (Shake Detection)
        float netAccel = Math.abs(totalAccel - SensorManager.GRAVITY_EARTH);
        long currentTime = System.currentTimeMillis();

        if (netAccel > SHAKE_THRESHOLD && (currentTime - lastShakeTime) > SHAKE_COOLDOWN_MS) {
            lastShakeTime = currentTime;
            shakeCount++;

            triggerShakeFeedback();
        }
    }

    /**
     * Menampilkan feedback visual singkat saat guncangan terdeteksi
     */
    private void triggerShakeFeedback() {
        chipShakeStatus.setText(R.string.shake_detected_msg);
        chipShakeStatus.setChipBackgroundColorResource(R.color.status_red_bg);
        chipShakeStatus.setTextColor(getColor(R.color.status_red));

        tvShakeCount.setText(String.format(Locale.getDefault(), getString(R.string.shake_count), shakeCount));
        Toast.makeText(this, R.string.msg_shake_reset, Toast.LENGTH_SHORT).show();

        // Reset puncak maksimum secara otomatis pada guncangan baru
        peakAcceleration = 0.0f;

        // Kembalikan status chip setelah 2 detik
        if (resetShakeRunnable != null) {
            handler.removeCallbacks(resetShakeRunnable);
        }
        resetShakeRunnable = () -> {
            chipShakeStatus.setText(R.string.shake_normal_msg);
            chipShakeStatus.setChipBackgroundColorResource(R.color.status_blue_bg);
            chipShakeStatus.setTextColor(getColor(R.color.status_blue));
        };
        handler.postDelayed(resetShakeRunnable, 2000);
    }

    /**
     * Mereset statistik dashboard
     */
    private void resetDashboardStatistics() {
        peakAcceleration = 0.0f;
        shakeCount = 0;
        updateAccelStatsUI();
        Toast.makeText(this, R.string.msg_reset_success, Toast.LENGTH_SHORT).show();
    }

    /**
     * Mengubah status badge ketersediaan sensor
     */
    private void updateBadgeStatus(TextView badgeView, boolean isAvailable) {
        if (isAvailable) {
            badgeView.setText(R.string.status_available);
            badgeView.setTextColor(getColor(R.color.status_green));
            badgeView.setBackgroundResource(R.color.status_green_bg);
        } else {
            badgeView.setText(R.string.status_unavailable);
            badgeView.setTextColor(getColor(R.color.status_red));
            badgeView.setBackgroundResource(R.color.status_red_bg);
        }
    }

    private void updateAccelStatsUI() {
        tvAccelMax.setText(String.format(Locale.getDefault(), getString(R.string.accel_max), peakAcceleration));
        tvShakeCount.setText(String.format(Locale.getDefault(), getString(R.string.shake_count), shakeCount));
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putFloat(KEY_PEAK_ACCEL, peakAcceleration);
        outState.putInt(KEY_SHAKE_COUNT, shakeCount);
    }
}