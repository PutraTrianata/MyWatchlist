package com.example.mywatchlist.fragment;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.mywatchlist.R;
import com.example.mywatchlist.activity.EditProfileActivity;
import com.example.mywatchlist.activity.LoginActivity;
import com.example.mywatchlist.api.ApiClient;
import com.example.mywatchlist.api.ApiService;
import com.example.mywatchlist.model.User;
import com.example.mywatchlist.model.WatchlistItem;
import com.example.mywatchlist.utils.SharedPrefManager;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private TextView tvUserName, tvUserEmail, tvMovieCount, tvCompletedCount, tvAvgRating;
    private Button btnLogout, btnEditProfile;
    private LinearLayout layoutLoggedIn, layoutNotLoggedIn;
    private Button btnLogin;
    private SharedPrefManager sharedPrefManager;
    private ActivityResultLauncher<Intent> editProfileLauncher;

    public ProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sharedPrefManager = SharedPrefManager.getInstance(requireContext());

        // Initialize the launcher for EditProfileActivity
        editProfileLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        User updatedUser = result.getData().getParcelableExtra("UPDATED_USER");
                        if (updatedUser != null) {
                            // Update SharedPreferences
                            sharedPrefManager.saveUser(updatedUser);
                            // Refresh the UI
                            loadUserData();
                            Toast.makeText(getContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews(view);
        setupClickListeners();
    }

    private void initViews(View view) {
        tvUserName = view.findViewById(R.id.tvUserName);
        tvUserEmail = view.findViewById(R.id.tvUserEmail);
        tvMovieCount = view.findViewById(R.id.tvMovieCount);
        tvCompletedCount = view.findViewById(R.id.tvCompletedCount);
        tvAvgRating = view.findViewById(R.id.tvAvgRating);

        btnLogout = view.findViewById(R.id.btnLogout);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);
        btnLogin = view.findViewById(R.id.btnLogin);

        layoutLoggedIn = view.findViewById(R.id.layoutLoggedIn);
        layoutNotLoggedIn = view.findViewById(R.id.layoutNotLoggedIn);
    }

    private void setupClickListeners() {
        btnLogout.setOnClickListener(v -> logoutUser());
        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EditProfileActivity.class);
            intent.putExtra("USER_NAME", tvUserName.getText().toString());
            intent.putExtra("USER_EMAIL", tvUserEmail.getText().toString());
            editProfileLauncher.launch(intent);
        });
        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            startActivity(intent);
        });
    }

    private void checkLoginStatus() {
        if (sharedPrefManager.isLoggedIn()) {
            layoutLoggedIn.setVisibility(View.VISIBLE);
            layoutNotLoggedIn.setVisibility(View.GONE);

            loadUserData();
            fetchAndCalculateStats();
        } else {
            layoutLoggedIn.setVisibility(View.GONE);
            layoutNotLoggedIn.setVisibility(View.VISIBLE);
        }
    }

    private void loadUserData() {
        String userName = sharedPrefManager.getUserName();
        String userEmail = sharedPrefManager.getUserEmail();

        tvUserName.setText(userName);
        tvUserEmail.setText(userEmail);
    }

    private void fetchAndCalculateStats() {
        if (!sharedPrefManager.isLoggedIn()) return;

        ApiService apiService = ApiClient.getClient(requireContext()).create(ApiService.class);
        Call<List<WatchlistItem>> call = apiService.getMyWatchlist();

        call.enqueue(new Callback<List<WatchlistItem>>() {
            @Override
            public void onResponse(Call<List<WatchlistItem>> call, Response<List<WatchlistItem>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    calculateAndDisplayStats(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<WatchlistItem>> call, Throwable t) {
                // Silently fail, stats are not critical
            }
        });
    }

    private void calculateAndDisplayStats(List<WatchlistItem> items) {
        int totalMovies = items.size();
        int completedMovies = 0;
        float totalRating = 0;
        int ratedMovies = 0;

        for (WatchlistItem item : items) {
            if ("completed".equalsIgnoreCase(item.getStatus())) {
                completedMovies++;
            }
            if (item.getUserRating() != null && item.getUserRating() > 0) {
                totalRating += item.getUserRating();
                ratedMovies++;
            }
        }

        float averageRating = (ratedMovies > 0) ? totalRating / ratedMovies : 0;

        tvMovieCount.setText(String.valueOf(totalMovies));
        tvCompletedCount.setText(String.valueOf(completedMovies));
        tvAvgRating.setText(String.format(Locale.US, "%.1f", averageRating));
    }

    private void logoutUser() {
        if (sharedPrefManager.isLoggedIn()) {
            ApiService apiService = ApiClient.getClient(requireContext()).create(ApiService.class);
            Call<Void> call = apiService.logoutUser();

            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    sharedPrefManager.clear();
                    Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
                    checkLoginStatus();

                    if (getActivity() != null) {
                        Intent intent = new Intent(getActivity(), LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        getActivity().finish();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    sharedPrefManager.clear();
                    checkLoginStatus();
                    Toast.makeText(getContext(), "Logged out locally", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        checkLoginStatus();
    }
}
