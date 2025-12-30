package com.example.cleanghar.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.example.cleanghar.R;
import com.example.cleanghar.utils.Constants;
import com.example.cleanghar.utils.PreferenceManager;

public class RoleSelectActivity extends AppCompatActivity {

    private CardView cardCustomer;
    private CardView cardCleaner;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_select);

        preferenceManager = new PreferenceManager(this);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        cardCustomer = findViewById(R.id.cardCustomer);
        cardCleaner = findViewById(R.id.cardCleaner);
    }

    private void setupClickListeners() {
        cardCustomer.setOnClickListener(v -> selectRole(Constants.ROLE_CUSTOMER));
        cardCleaner.setOnClickListener(v -> selectRole(Constants.ROLE_CLEANER));
    }

    private void selectRole(String role) {
        preferenceManager.setUserRole(role);

        Toast.makeText(this,
            role.equals(Constants.ROLE_CUSTOMER) ?
                "Customer role selected" : "Cleaner role selected",
            Toast.LENGTH_SHORT).show();

        // Navigate to Phone Login Activity
        Intent intent = new Intent(this, PhoneLoginActivity.class);
        startActivity(intent);
        finish();
    }
}
