package com.example.cleanghar.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import com.example.cleanghar.R;
import com.example.cleanghar.utils.Constants;
import com.example.cleanghar.utils.PreferenceManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProfileSetupActivity extends AppCompatActivity {

    private TextInputEditText etFullName;
    private Spinner spinnerArea;
    private Button btnCompleteProfile;
    private Button btnSelectPhoto;
    private ImageView ivProfilePhoto;
    private CheckBox cbBaneshwor;
    private CheckBox cbKoteshwor;
    private SwitchCompat switchAvailability;
    private ProgressBar progressBar;
    private View cleanerFieldsSection;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;
    private FirebaseStorage storage;
    private PreferenceManager preferenceManager;

    private Uri selectedImageUri;
    private String userRole;
    private String userId;

    private final ActivityResultLauncher<String> imagePickerLauncher =
        registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                selectedImageUri = uri;
                ivProfilePhoto.setImageURI(uri);
            }
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_setup);

        initViews();
        initFirebase();
        setupAreaSpinner();
        setupRoleBasedUI();
        setupClickListeners();
    }

    private void initViews() {
        etFullName = findViewById(R.id.etFullName);
        spinnerArea = findViewById(R.id.spinnerArea);
        btnCompleteProfile = findViewById(R.id.btnCompleteProfile);
        btnSelectPhoto = findViewById(R.id.btnSelectPhoto);
        ivProfilePhoto = findViewById(R.id.ivProfilePhoto);
        cbBaneshwor = findViewById(R.id.cbBaneshwor);
        cbKoteshwor = findViewById(R.id.cbKoteshwor);
        switchAvailability = findViewById(R.id.switchAvailability);
        progressBar = findViewById(R.id.progressBar);
        cleanerFieldsSection = findViewById(R.id.cleanerFieldsSection);
    }

    private void initFirebase() {
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        preferenceManager = new PreferenceManager(this);

        userRole = preferenceManager.getUserRole();
        userId = firebaseAuth.getCurrentUser() != null ?
                firebaseAuth.getCurrentUser().getUid() : null;
    }

    private void setupAreaSpinner() {
        String[] areas = {Constants.AREA_BANESHWOR, Constants.AREA_KOTESHWOR};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, areas);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerArea.setAdapter(adapter);
    }

    private void setupRoleBasedUI() {
        if (Constants.ROLE_CLEANER.equals(userRole)) {
            cleanerFieldsSection.setVisibility(View.VISIBLE);
        }
    }

    private void setupClickListeners() {
        btnSelectPhoto.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
        btnCompleteProfile.setOnClickListener(v -> completeProfile());
    }

    private void completeProfile() {
        String fullName = etFullName.getText().toString().trim();
        String defaultArea = spinnerArea.getSelectedItem().toString();

        if (TextUtils.isEmpty(fullName)) {
            etFullName.setError("Full name is required");
            etFullName.requestFocus();
            return;
        }

        if (Constants.ROLE_CLEANER.equals(userRole)) {
            if (!cbBaneshwor.isChecked() && !cbKoteshwor.isChecked()) {
                Toast.makeText(this, "Select at least one area to serve",
                    Toast.LENGTH_SHORT).show();
                return;
            }
        }

        showLoading(true);
        preferenceManager.setUserName(fullName);

        if (Constants.ROLE_CLEANER.equals(userRole) && selectedImageUri != null) {
            uploadPhotoAndCreateProfile(fullName, defaultArea);
        } else {
            createUserProfile(fullName, defaultArea, null);
        }
    }

    private void uploadPhotoAndCreateProfile(String fullName, String defaultArea) {
        StorageReference photoRef = storage.getReference()
            .child("cleaner_photos/" + userId + ".jpg");

        photoRef.putFile(selectedImageUri)
            .addOnSuccessListener(taskSnapshot -> {
                photoRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    createUserProfile(fullName, defaultArea, uri.toString());
                });
            })
            .addOnFailureListener(e -> {
                Toast.makeText(this, "Failed to upload photo", Toast.LENGTH_SHORT).show();
                createUserProfile(fullName, defaultArea, null);
            });
    }

    private void createUserProfile(String fullName, String defaultArea, String photoUrl) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("uid", userId);
        userData.put("phone", preferenceManager.getUserPhone());
        userData.put("fullName", fullName);
        userData.put("role", userRole);
        userData.put("defaultAreaId", defaultArea);
        userData.put("createdAt", System.currentTimeMillis());
        userData.put("isBlocked", false);

        firestore.collection(Constants.COLLECTION_USERS)
            .document(userId)
            .set(userData)
            .addOnSuccessListener(aVoid -> {
                if (Constants.ROLE_CLEANER.equals(userRole)) {
                    createCleanerProfile(fullName, photoUrl);
                } else {
                    navigateToHome();
                }
            })
            .addOnFailureListener(e -> {
                showLoading(false);
                Toast.makeText(this, "Failed to create profile", Toast.LENGTH_SHORT).show();
            });
    }

    private void createCleanerProfile(String fullName, String photoUrl) {
        List<String> areaIds = new ArrayList<>();
        if (cbBaneshwor.isChecked()) areaIds.add(Constants.AREA_BANESHWOR);
        if (cbKoteshwor.isChecked()) areaIds.add(Constants.AREA_KOTESHWOR);

        Map<String, Object> cleanerData = new HashMap<>();
        cleanerData.put("uid", userId);
        cleanerData.put("phone", preferenceManager.getUserPhone());
        cleanerData.put("fullName", fullName);
        cleanerData.put("photoUrl", photoUrl != null ? photoUrl : "");
        cleanerData.put("areaIds", areaIds);
        cleanerData.put("isAvailable", switchAvailability.isChecked());
        cleanerData.put("isApproved", false);
        cleanerData.put("createdAt", System.currentTimeMillis());
        cleanerData.put("ratingAvg", 0.0);
        cleanerData.put("ratingCount", 0);

        firestore.collection(Constants.COLLECTION_CLEANERS)
            .document(userId)
            .set(cleanerData)
            .addOnSuccessListener(aVoid -> navigateToHome())
            .addOnFailureListener(e -> {
                showLoading(false);
                Toast.makeText(this, "Failed to create cleaner profile",
                    Toast.LENGTH_SHORT).show();
            });
    }

    private void navigateToHome() {
        showLoading(false);
        Intent intent;
        if (Constants.ROLE_CUSTOMER.equals(userRole)) {
            intent = new Intent(this, CustomerHomeActivity.class);
        } else {
            intent = new Intent(this, CleanerHomeActivity.class);
        }
        startActivity(intent);
        finish();
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnCompleteProfile.setEnabled(!show);
    }
}

