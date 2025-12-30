package com.example.cleanghar.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.example.cleanghar.R;
import com.example.cleanghar.utils.PreferenceManager;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 2000;
    private PreferenceManager preferenceManager;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        FirebaseApp.initializeApp(this);
        firebaseAuth = FirebaseAuth.getInstance();
        preferenceManager = new PreferenceManager(this);

        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                navigateToNextScreen();
            }
        }, SPLASH_DURATION);
    }

    private void navigateToNextScreen() {
        Intent intent;

        if (!preferenceManager.isOnboardingCompleted()) {
            intent = new Intent(SplashActivity.this, OnboardingActivity.class);
        }
        else if (!preferenceManager.isLoggedIn()) {
            intent = new Intent(SplashActivity.this, RoleSelectActivity.class);
        }
        else {
            String role = preferenceManager.getUserRole();
            FirebaseUser currentUser = firebaseAuth.getCurrentUser();
            if (currentUser == null) {
                preferenceManager.clearAll();
                intent = new Intent(SplashActivity.this, RoleSelectActivity.class);
            } else {
                if ("customer".equals(role)) {
                    intent = new Intent(SplashActivity.this, CustomerHomeActivity.class);
                } else if ("cleaner".equals(role)) {
                    intent = new Intent(SplashActivity.this, CleanerHomeActivity.class);
                } else {
                    intent = new Intent(SplashActivity.this, RoleSelectActivity.class);
                }
            }
        }

        startActivity(intent);
        finish();
    }
}

