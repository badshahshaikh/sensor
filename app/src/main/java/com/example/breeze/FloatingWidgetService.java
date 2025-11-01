package com.example.breeze;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.os.Looper;
import android.os.Handler;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.view.ContextThemeWrapper;


public class FloatingWidgetService extends Service {

    private WindowManager windowManager;
    private View floatingView;


    public void onCreate() {
        super.onCreate();
        Context themedContext = new ContextThemeWrapper(this, R.style.Theme_Breeze);

        floatingView = LayoutInflater.from(themedContext).inflate(R.layout.floating_button, null);

        int layoutFlag = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                layoutFlag,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
                PixelFormat.TRANSLUCENT);

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 0;
        params.y = 100;

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        windowManager.addView(floatingView, params);

        // Handle click
//        floatingView.findViewById(R.id.fab).setOnClickListener(v ->
//                Toast.makeText(this, "Floating button clicked!", Toast.LENGTH_SHORT).show());

        showFloatingMsg();
//        openBigBoxOnFloating();
//        displayMessages();
//        checkMessageVendor();
//        saveMessageVendor();
//        fetchAmount();
//        fetchCrDrAmt();
//        fetchCurrentBalance();

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (floatingView != null) windowManager.removeView(floatingView);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    public void showFloatingMsg(){

        floatingView.findViewById(R.id.fab).setOnClickListener(v -> {
            TextView toastView = new TextView(this);
            toastView.setText("Floating button clicked!");
            toastView.setTextColor(Color.WHITE);
            toastView.setTextSize(16f); // Text size

            // Rounded corners & background
            GradientDrawable background = new GradientDrawable();
            background.setColor(Color.parseColor("#333333")); // Dark gray
            background.setCornerRadius(25); // Rounded corners
            toastView.setBackground(background);

            WindowManager.LayoutParams toastParams = new WindowManager.LayoutParams(
                    600, // width in pixels
                    200, // height in pixels
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                            | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    PixelFormat.TRANSLUCENT
            );
            toastParams.gravity = Gravity.TOP | Gravity.START;
            toastParams.x = 200; // Adjust horizontal position
            toastParams.y = 400; // Adjust vertical position

            windowManager.addView(toastView, toastParams);

            // Auto-remove after 2 seconds
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    windowManager.removeView(toastView);
                } catch (Exception ignored) {}
            }, 2500);
        });

    }


}