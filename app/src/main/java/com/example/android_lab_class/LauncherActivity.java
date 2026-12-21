package com.example.android_lab_class;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class LauncherActivity extends AppCompatActivity {

    private Button mContactNavBtn;
    private Button mInternetNavBtn;
    private Button mMapsNavBtn;
    private Button mDemoNavBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_launcher);

        bindNavigationButtons();
        attachRouteListeners();
    }

    private void bindNavigationButtons() {
        mContactNavBtn = findViewById(R.id.btn_launch_contact_manager);
        mInternetNavBtn = findViewById(R.id.btn_launch_internet_form);
        mMapsNavBtn = findViewById(R.id.btn_launch_maps_view);
        mDemoNavBtn = findViewById(R.id.btn_launch_demo_view);
    }

    private void attachRouteListeners() {
        mContactNavBtn.setOnClickListener(v -> launchActivityScreen(MainActivity.class));
        mInternetNavBtn.setOnClickListener(v -> launchActivityScreen(InternetConnectivity.class));
        mMapsNavBtn.setOnClickListener(v -> launchActivityScreen(MapsActivity.class));
        mDemoNavBtn.setOnClickListener(v -> launchActivityScreen(DemoActivity.class));
    }

    private void launchActivityScreen(Class<?> screenClass) {
        Intent intent = new Intent(LauncherActivity.this, screenClass);
        startActivity(intent);
    }
}
