package com.example.mywatchlist.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mywatchlist.R;
import com.example.mywatchlist.utils.SharedPrefManager;

public class SettingsActivity extends AppCompatActivity {

    private Switch switchDarkMode, switchNotifications;
    private Button btnSave, btnBack;
    private SharedPrefManager sharedPrefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        sharedPrefManager = SharedPrefManager.getInstance(this);

        initViews();
        setupClickListeners();
        loadSettings();
    }

    private void initViews() {
        switchDarkMode = findViewById(R.id.switchDarkMode);
        switchNotifications = findViewById(R.id.switchNotifications);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> {
            finish(); // Kembali ke activity sebelumnya
        });

        btnSave.setOnClickListener(v -> {
            saveSettings();
            Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void loadSettings() {
        // Load settings dari SharedPreferences
        // Ini contoh sederhana
        switchNotifications.setChecked(true); // Default enabled
    }

    private void saveSettings() {
        // Simpan settings ke SharedPreferences
        boolean darkMode = switchDarkMode.isChecked();
        boolean notifications = switchNotifications.isChecked();

        // Anda bisa simpan ke SharedPrefManager
        // sharedPrefManager.saveSetting("dark_mode", darkMode);
        // sharedPrefManager.saveSetting("notifications", notifications);
    }
}