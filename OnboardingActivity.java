package com.example.cleanghar.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.example.cleanghar.R;
import com.example.cleanghar.adapters.OnboardingViewPagerAdapter;
import com.example.cleanghar.models.OnboardingItem;
import com.example.cleanghar.utils.PreferenceManager;
import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private Button btnNext;
    private Button btnSkip;
    private Button btnGetStarted;
    private View indicator1, indicator2, indicator3;
    private PreferenceManager preferenceManager;
    private List<OnboardingItem> onboardingItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        preferenceManager = new PreferenceManager(this);

        initViews();
        setupOnboardingItems();
        setupViewPager();
        setupClickListeners();
    }

    private void initViews() {
        viewPager = findViewById(R.id.viewPager);
        btnNext = findViewById(R.id.btnNext);
        btnSkip = findViewById(R.id.btnSkip);
        btnGetStarted = findViewById(R.id.btnGetStarted);
        indicator1 = findViewById(R.id.indicator1);
        indicator2 = findViewById(R.id.indicator2);
        indicator3 = findViewById(R.id.indicator3);
    }

    private void setupOnboardingItems() {
        onboardingItems = new ArrayList<>();
        onboardingItems.add(new OnboardingItem(
            R.mipmap.ic_launcher,
            getString(R.string.onboarding_title_1),
            getString(R.string.onboarding_desc_1)
        ));
        onboardingItems.add(new OnboardingItem(
            R.mipmap.ic_launcher,
            getString(R.string.onboarding_title_2),
            getString(R.string.onboarding_desc_2)
        ));
        onboardingItems.add(new OnboardingItem(
            R.mipmap.ic_launcher,
            getString(R.string.onboarding_title_3),
            getString(R.string.onboarding_desc_3)
        ));
    }

    private void setupViewPager() {
        OnboardingViewPagerAdapter adapter = new OnboardingViewPagerAdapter(onboardingItems);
        viewPager.setAdapter(adapter);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateIndicators(position);
                updateButtons(position);
            }
        });
    }

    private void updateIndicators(int position) {
        indicator1.setBackgroundResource(position == 0 ? R.drawable.indicator_active : R.drawable.indicator_inactive);
        indicator2.setBackgroundResource(position == 1 ? R.drawable.indicator_active : R.drawable.indicator_inactive);
        indicator3.setBackgroundResource(position == 2 ? R.drawable.indicator_active : R.drawable.indicator_inactive);
    }

    private void updateButtons(int position) {
        if (position == 2) {
            btnNext.setVisibility(View.GONE);
            btnSkip.setVisibility(View.GONE);
            btnGetStarted.setVisibility(View.VISIBLE);
        } else {
            btnNext.setVisibility(View.VISIBLE);
            btnSkip.setVisibility(View.VISIBLE);
            btnGetStarted.setVisibility(View.GONE);
        }
    }

    private void setupClickListeners() {
        btnNext.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();
            if (currentItem < onboardingItems.size() - 1) {
                viewPager.setCurrentItem(currentItem + 1);
            }
        });

        btnSkip.setOnClickListener(v -> finishOnboarding());

        btnGetStarted.setOnClickListener(v -> finishOnboarding());
    }

    private void finishOnboarding() {
        preferenceManager.setOnboardingCompleted(true);
        Intent intent = new Intent(OnboardingActivity.this, RoleSelectActivity.class);
        startActivity(intent);
        finish();
    }
}

