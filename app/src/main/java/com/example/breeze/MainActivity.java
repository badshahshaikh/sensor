package com.example.breeze;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.Manifest;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.example.breeze.R;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_OVERLAY_PERMISSION = 100;
    private static final int REQ_READ_SMS = 101;

    private Button btnOpenDashboard;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        startService(new Intent(this, FloatingWidgetService.class));
        if (checkOverlayPermission()) {
            startFloatingWidgetService();
        } else {
            requestOverlayPermission();
        }

        if ( checkSmsPermission() ) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_SMS},
                    REQ_READ_SMS);
        } else {
            loadSmsAndShow();
        }

        // Initialize button
        btnOpenDashboard = findViewById(R.id.btn_open_dashboard);

        // Set click listener
        btnOpenDashboard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create intent to open SensorDashboardActivity
                Intent intent = new Intent(MainActivity.this, SensorDashboardActivity.class);
                startActivity(intent);

                // Optional: Add transition animation
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });



    }

    private boolean checkSmsPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS)
                != PackageManager.PERMISSION_GRANTED;
    }

    private boolean checkOverlayPermission() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.M
                || Settings.canDrawOverlays(this);
    }

    private void requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            Toast.makeText(this, "Please grant overlay permission", Toast.LENGTH_LONG).show();
            startActivityForResult(intent, REQUEST_OVERLAY_PERMISSION);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_OVERLAY_PERMISSION) {
            if (Settings.canDrawOverlays(this)) {
                startFloatingWidgetService();
            } else {
                Toast.makeText(this, "Overlay permission not granted", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void startFloatingWidgetService() {
        Intent intent = new Intent(this, FloatingWidgetService.class);
        startService(intent);
    }

    private void loadSmsAndShow() {
        Executors.newSingleThreadExecutor().execute(() -> {
            SmsUtils.SmsCategory category = SmsUtils.readAndCategorizeSms(this);
//            runOnUiThread(() -> {
//                // Example: log first 10 messages
//                for (Sms s : list) {
//                    if ("JD-KOTAKB-S".equals(s.address)) {
//                        Log.d("SMS", "From: " + s.address + " Body: " + s.body);
//                    }
//                }
//
//                // Show total count in a TextView (optional)
//                TextView tvSmsCount = findViewById(R.id.tv_sms_count);
//                tvSmsCount.setText("Total SMS: " + list.size());
//
//                // TODO: If you want, populate a RecyclerView with smsList
//
//            });
            runOnUiThread(() -> {
                List<Sms> sent = category.sent;
                List<Sms> received = category.received;
                Log.d("SMS", "Sent count: " + sent.size());
                Log.d("SMS", "Received count: " + received.size());

                for (Sms s : sent) {
                    Log.d("SMS", " SENT : " + s.address + " Body: " + s.body + " Date: " + s.date );
                }
                for (Sms s : received) {
                    Log.d("SMS", " RECEIVED : " + s.address + " Body: " + s.body + " Date: " + s.date );
                }




                if (!sent.isEmpty()) {
                    TextView tvSent = findViewById(R.id.tv_sent);
                    tvSent.setText("First sent: " + sent.get(0).body);
                }
                if (!received.isEmpty()) {
                    TextView tvReceived = findViewById(R.id.tv_received);
                    tvReceived.setText("First received: " + received.get(0).body);
                }
            });

        });
    }




}
