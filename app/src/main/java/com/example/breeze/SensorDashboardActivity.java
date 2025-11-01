package com.example.breeze;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import com.example.breeze.R;

import java.util.concurrent.Executor;

public class SensorDashboardActivity extends AppCompatActivity implements SensorEventListener {

    // Sensor Manager
    private SensorManager sensorManager;

    // Sensors
    private Sensor accelerometer;
    private Sensor gyroscope;
    private Sensor lightSensor;
    private Sensor pressureSensor;

    // Accelerometer TextViews
    private TextView accelX, accelY, accelZ;

    // Gyroscope TextViews
    private TextView gyroX, gyroY, gyroZ;

    // Light Sensor
    private TextView lightValue;
    private ProgressBar lightProgress;

    // Pressure Sensor
    private TextView pressureValue;
    private ProgressBar pressureProgress;

    // Biometric
    private Button btnFingerprint, btnFace;
    private TextView fingerprintStatus, faceStatus;
    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensor_dashboard);

        // Initialize Sensor Manager
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        // Initialize Sensors
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE);

        // Initialize Views
        initializeViews();

        // Setup Biometric Authentication
        setupBiometricAuthentication();

        // Check sensor availability
        checkSensorAvailability();
    }

    private void initializeViews() {
        // Accelerometer
        accelX = findViewById(R.id.accel_x);
        accelY = findViewById(R.id.accel_y);
        accelZ = findViewById(R.id.accel_z);

        // Gyroscope
        gyroX = findViewById(R.id.gyro_x);
        gyroY = findViewById(R.id.gyro_y);
        gyroZ = findViewById(R.id.gyro_z);

        // Light Sensor
        lightValue = findViewById(R.id.light_value);
        lightProgress = findViewById(R.id.light_progress);

        // Pressure Sensor
        pressureValue = findViewById(R.id.pressure_value);
        pressureProgress = findViewById(R.id.pressure_progress);

        // Biometric
        btnFingerprint = findViewById(R.id.btn_fingerprint);
        btnFace = findViewById(R.id.btn_face);
        fingerprintStatus = findViewById(R.id.fingerprint_status);
        faceStatus = findViewById(R.id.face_status);

        // Set button click listeners
        btnFingerprint.setOnClickListener(v -> authenticateUser());
        btnFace.setOnClickListener(v -> authenticateUser());
    }

    private void checkSensorAvailability() {
        if (accelerometer == null) {
            Toast.makeText(this, "Accelerometer not available", Toast.LENGTH_SHORT).show();
        }
        if (gyroscope == null) {
            Toast.makeText(this, "Gyroscope not available", Toast.LENGTH_SHORT).show();
        }
        if (lightSensor == null) {
            Toast.makeText(this, "Light sensor not available", Toast.LENGTH_SHORT).show();
            lightValue.setText("N/A");
        }
        if (pressureSensor == null) {
            Toast.makeText(this, "Pressure sensor not available", Toast.LENGTH_SHORT).show();
            pressureValue.setText("N/A");
        }
    }

    private void setupBiometricAuthentication() {
        BiometricManager biometricManager = BiometricManager.from(this);

        // Check if biometric authentication is available
        switch (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG |
                BiometricManager.Authenticators.DEVICE_CREDENTIAL)) {
            case BiometricManager.BIOMETRIC_SUCCESS:
                fingerprintStatus.setText("Ready to scan");
                faceStatus.setText("Ready to scan");
                break;
            case BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE:
                fingerprintStatus.setText("No biometric hardware");
                faceStatus.setText("No biometric hardware");
                btnFingerprint.setEnabled(false);
                btnFace.setEnabled(false);
                break;
            case BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE:
                fingerprintStatus.setText("Hardware unavailable");
                faceStatus.setText("Hardware unavailable");
                btnFingerprint.setEnabled(false);
                btnFace.setEnabled(false);
                break;
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                fingerprintStatus.setText("No biometrics enrolled");
                faceStatus.setText("No biometrics enrolled");
                break;
        }

        // Setup BiometricPrompt
        Executor executor = ContextCompat.getMainExecutor(this);
        biometricPrompt = new BiometricPrompt(this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode, CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                fingerprintStatus.setText("Error: " + errString);
                faceStatus.setText("Error: " + errString);
            }

            @Override
            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                fingerprintStatus.setText("✓ Authentication successful!");
                faceStatus.setText("✓ Authentication successful!");
                Toast.makeText(SensorDashboardActivity.this, "Authentication successful!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                fingerprintStatus.setText("✗ Authentication failed");
                faceStatus.setText("✗ Authentication failed");
            }
        });

        // Setup prompt info
        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Biometric Authentication")
                .setSubtitle("Authenticate using your biometric credential")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG |
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                .build();
    }

    private void authenticateUser() {
        fingerprintStatus.setText("Scanning...");
        faceStatus.setText("Scanning...");
        biometricPrompt.authenticate(promptInfo);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        // Get sensor type
        Sensor sensor = event.sensor;

        if (sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            // Update Accelerometer values
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            accelX.setText(String.format("%.2f", x));
            accelY.setText(String.format("%.2f", y));
            accelZ.setText(String.format("%.2f", z));

        } else if (sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            // Update Gyroscope values
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            gyroX.setText(String.format("%.2f", x));
            gyroY.setText(String.format("%.2f", y));
            gyroZ.setText(String.format("%.2f", z));

        } else if (sensor.getType() == Sensor.TYPE_LIGHT) {
            // Update Light Sensor value
            float lux = event.values[0];
            lightValue.setText(String.valueOf((int) lux));

            // Update progress bar (0-40000 lux typical range)
            int progress = (int) Math.min((lux / 40000.0f) * 100, 100);
            lightProgress.setProgress(progress);

        } else if (sensor.getType() == Sensor.TYPE_PRESSURE) {
            // Update Pressure Sensor value
            float pressure = event.values[0];
            pressureValue.setText(String.valueOf((int) pressure));

            // Update progress bar (950-1050 hPa typical range)
            int progress = (int) (((pressure - 950) / 100.0f) * 100);
            progress = Math.max(0, Math.min(progress, 100));
            pressureProgress.setProgress(progress);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Handle accuracy changes if needed
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Register sensor listeners
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        }
        if (gyroscope != null) {
            sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_NORMAL);
        }
        if (lightSensor != null) {
            sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
        if (pressureSensor != null) {
            sensorManager.registerListener(this, pressureSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        // Unregister sensor listeners to save battery
        sensorManager.unregisterListener(this);
    }
}