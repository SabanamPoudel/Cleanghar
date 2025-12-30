package com.example.cleanghar.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.cleanghar.R;
import com.example.cleanghar.utils.PreferenceManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.concurrent.TimeUnit;

public class PhoneLoginActivity extends AppCompatActivity {

    private TextInputEditText etPhoneNumber;
    private TextInputEditText etOtp;
    private Button btnSendOtp;
    private Button btnVerifyOtp;
    private TextView tvResendOtp;
    private ProgressBar progressBar;
    private View otpSection;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;
    private PreferenceManager preferenceManager;

    private String verificationId;
    private PhoneAuthProvider.ForceResendingToken resendToken;
    private String phoneNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_phone_login);

        initViews();
        initFirebase();
        setupClickListeners();
    }

    private void initViews() {
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etOtp = findViewById(R.id.etOtp);
        btnSendOtp = findViewById(R.id.btnSendOtp);
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp);
        tvResendOtp = findViewById(R.id.tvResendOtp);
        progressBar = findViewById(R.id.progressBar);
        otpSection = findViewById(R.id.otpSection);
    }

    private void initFirebase() {
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        preferenceManager = new PreferenceManager(this);
    }

    private void setupClickListeners() {
        btnSendOtp.setOnClickListener(v -> sendOtp());
        btnVerifyOtp.setOnClickListener(v -> verifyOtp());
        tvResendOtp.setOnClickListener(v -> resendOtp());
    }

    private void sendOtp() {
        phoneNumber = etPhoneNumber.getText().toString().trim();

        if (TextUtils.isEmpty(phoneNumber)) {
            etPhoneNumber.setError("Phone number is required");
            etPhoneNumber.requestFocus();
            return;
        }

        if (!phoneNumber.startsWith("+977")) {
            etPhoneNumber.setError("Use Nepal format: +977 98XXXXXXXX");
            etPhoneNumber.requestFocus();
            return;
        }

        showLoading(true);

        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(phoneAuthCallbacks)
                .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void resendOtp() {
        if (resendToken == null) {
            Toast.makeText(this, "Please wait before resending", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(phoneAuthCallbacks)
                .setForceResendingToken(resendToken)
                .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void verifyOtp() {
        String otp = etOtp.getText().toString().trim();

        if (TextUtils.isEmpty(otp)) {
            etOtp.setError("OTP is required");
            etOtp.requestFocus();
            return;
        }

        if (otp.length() != 6) {
            etOtp.setError("Enter valid 6-digit OTP");
            etOtp.requestFocus();
            return;
        }

        showLoading(true);

        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, otp);
        signInWithCredential(credential);
    }

    private final PhoneAuthProvider.OnVerificationStateChangedCallbacks phoneAuthCallbacks =
            new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

        @Override
        public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
            signInWithCredential(credential);
        }

        @Override
        public void onVerificationFailed(@NonNull FirebaseException e) {
            showLoading(false);
            Toast.makeText(PhoneLoginActivity.this,
                "Verification failed: " + e.getMessage(),
                Toast.LENGTH_LONG).show();
        }

        @Override
        public void onCodeSent(@NonNull String verificationId,
                @NonNull PhoneAuthProvider.ForceResendingToken token) {
            showLoading(false);
            PhoneLoginActivity.this.verificationId = verificationId;
            PhoneLoginActivity.this.resendToken = token;

            otpSection.setVisibility(View.VISIBLE);
            btnSendOtp.setEnabled(false);
            Toast.makeText(PhoneLoginActivity.this,
                "OTP sent to " + phoneNumber,
                Toast.LENGTH_SHORT).show();
        }
    };

    private void signInWithCredential(PhoneAuthCredential credential) {
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    showLoading(false);

                    if (task.isSuccessful() && task.getResult().getUser() != null) {
                        String userId = task.getResult().getUser().getUid();
                        preferenceManager.setUserId(userId);
                        preferenceManager.setUserPhone(phoneNumber);

                        checkIfUserExists(userId);
                    } else {
                        Toast.makeText(this,
                            "Authentication failed",
                            Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void checkIfUserExists(String userId) {
        firestore.collection("users").document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Existing user - navigate to home
                        String role = preferenceManager.getUserRole();
                        navigateToHome(role);
                    } else {
                        // New user - go to profile setup
                        navigateToProfileSetup();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this,
                        "Error checking user: " + e.getMessage(),
                        Toast.LENGTH_SHORT).show();
                    navigateToProfileSetup();
                });
    }

    private void navigateToProfileSetup() {
        Intent intent = new Intent(this, ProfileSetupActivity.class);
        startActivity(intent);
        finish();
    }

    private void navigateToHome(String role) {
        Intent intent;
        if ("customer".equals(role)) {
            intent = new Intent(this, CustomerHomeActivity.class);
        } else {
            intent = new Intent(this, CleanerHomeActivity.class);
        }
        startActivity(intent);
        finish();
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSendOtp.setEnabled(!show);
        btnVerifyOtp.setEnabled(!show);
    }
}

