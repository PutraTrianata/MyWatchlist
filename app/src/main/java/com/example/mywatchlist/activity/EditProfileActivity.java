package com.example.mywatchlist.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mywatchlist.R;
import com.example.mywatchlist.api.ApiClient;
import com.example.mywatchlist.api.ApiService;
import com.example.mywatchlist.model.AuthResponse;
import com.example.mywatchlist.model.User;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileActivity extends AppCompatActivity {

    private static final String TAG = "EditProfileActivity";
    private EditText etName, etEmail;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        initViews();

        Intent intent = getIntent();
        String currentName = intent.getStringExtra("USER_NAME");
        String currentEmail = intent.getStringExtra("USER_EMAIL");

        etName.setText(currentName);
        etEmail.setText(currentEmail);

        btnSave.setOnClickListener(v -> saveProfileChanges());
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        btnSave = findViewById(R.id.btnSave);
    }

    private void saveProfileChanges() {
        String newName = etName.getText().toString().trim();
        String newEmail = etEmail.getText().toString().trim();

        if (newName.isEmpty() || newEmail.isEmpty()) {
            Toast.makeText(this, "Name and email cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "Attempting to update profile for: " + newName);

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        ApiService.ProfileUpdateRequest request = new ApiService.ProfileUpdateRequest(newName, newEmail);

        apiService.updateProfile(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Profile updated successfully.");
                    Toast.makeText(EditProfileActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                    User updatedUser = response.body().getUser();
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("UPDATED_USER", updatedUser);
                    setResult(RESULT_OK, resultIntent);
                    finish();
                } else {
                    String errorMsg = "Failed to update profile. Response code: " + response.code();
                    Log.e(TAG, errorMsg);
                    Toast.makeText(EditProfileActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                String errorMsg = "Connection failure: " + t.getMessage();
                Log.e(TAG, errorMsg, t);
                Toast.makeText(EditProfileActivity.this, errorMsg, Toast.LENGTH_LONG).show();
            }
        });
    }
}
