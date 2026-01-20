package com.example.mywatchlist.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.mywatchlist.R;
import com.example.mywatchlist.activity.LoginActivity;
import com.example.mywatchlist.activity.SettingsActivity;
import com.example.mywatchlist.activity.WatchlistActivity;
import com.example.mywatchlist.api.ApiClient;
import com.example.mywatchlist.api.ApiService;
import com.example.mywatchlist.utils.SharedPrefManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private TextView tvUserName, tvUserEmail, tvMovieCount, tvCompletedCount, tvAvgRating;
    private Button btnLogout, btnEditProfile, btnSettings;
    private LinearLayout layoutLoggedIn, layoutNotLoggedIn;
    private Button btnLogin;
    private SharedPrefManager sharedPrefManager;

    public ProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sharedPrefManager = SharedPrefManager.getInstance(requireContext());

        initViews(view);
        setupClickListeners();
        checkLoginStatus();
    }

    private void initViews(View view) {
        tvUserName = view.findViewById(R.id.tvUserName);
        tvUserEmail = view.findViewById(R.id.tvUserEmail);
        tvMovieCount = view.findViewById(R.id.tvMovieCount);
        tvCompletedCount = view.findViewById(R.id.tvCompletedCount);
        tvAvgRating = view.findViewById(R.id.tvAvgRating);

        btnLogout = view.findViewById(R.id.btnLogout);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);
        btnSettings = view.findViewById(R.id.btnSettings);
        btnLogin = view.findViewById(R.id.btnLogin);

        layoutLoggedIn = view.findViewById(R.id.layoutLoggedIn);
        layoutNotLoggedIn = view.findViewById(R.id.layoutNotLoggedIn);
    }

    private void setupClickListeners() {
        // Logout button
        btnLogout.setOnClickListener(v -> logoutUser());

        // Edit Profile button
        btnEditProfile.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Edit profile feature coming soon", Toast.LENGTH_SHORT).show();
        });

        // Settings button
        btnSettings.setOnClickListener(v -> {
            // INTENT EXPLICIT ke SettingsActivity
            Intent intent = new Intent(getActivity(), SettingsActivity.class);
            startActivity(intent);
        });

        // Login button (when not logged in)
        btnLogin.setOnClickListener(v -> {
            // INTENT EXPLICIT ke LoginActivity
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            startActivity(intent);
        });
    }

    private void checkLoginStatus() {
        if (sharedPrefManager.isLoggedIn()) {
            // User is logged in
            layoutLoggedIn.setVisibility(View.VISIBLE);
            layoutNotLoggedIn.setVisibility(View.GONE);

            loadUserData();
            loadUserStats();
        } else {
            // User is not logged in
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

    private void loadUserStats() {
        if (!sharedPrefManager.isLoggedIn()) return;

        ApiService apiService = ApiClient.getClient(requireContext()).create(ApiService.class);
        Call<ApiService.StatsResponse> call = apiService.getWatchlistStats();

        call.enqueue(new Callback<ApiService.StatsResponse>() {
            @Override
            public void onResponse(Call<ApiService.StatsResponse> call,
                                   Response<ApiService.StatsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // GUNAKAN getTotalMovies() BUKAN getTotal_movies()
                    int totalMovies = response.body().getTotalMovies();
                    tvMovieCount.setText(String.valueOf(totalMovies));

                    // Jika StatsResponse punya field lain, tambahkan di sini
                    // tvCompletedCount.setText(String.valueOf(response.body().getCompletedMovies()));
                    // tvAvgRating.setText(String.format("%.1f", response.body().getAverageRating()));
                }
            }

            @Override
            public void onFailure(Call<ApiService.StatsResponse> call, Throwable t) {
                // Silent failure for stats
            }
        });
    }

    private void logoutUser() {
        if (sharedPrefManager.isLoggedIn()) {
            // Call logout API
            ApiService apiService = ApiClient.getClient(requireContext()).create(ApiService.class);
            Call<Void> call = apiService.logoutUser();

            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    // Clear local data regardless of API response
                    sharedPrefManager.clear();

                    Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();

                    // Refresh UI
                    checkLoginStatus();

                    // Optional: Go to login screen
                    if (getActivity() != null) {
                        Intent intent = new Intent(getActivity(), LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        getActivity().finish();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    // Even if API fails, clear local data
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
        // Refresh login status when fragment resumes
        checkLoginStatus();
    }
}