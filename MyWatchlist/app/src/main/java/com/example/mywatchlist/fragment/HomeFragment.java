package com.example.mywatchlist.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mywatchlist.R;
import com.example.mywatchlist.activity.MovieListActivity;
import com.example.mywatchlist.activity.WatchlistActivity;
import com.example.mywatchlist.adapter.MovieAdapter;
import com.example.mywatchlist.api.ApiClient;
import com.example.mywatchlist.api.ApiService;
import com.example.mywatchlist.model.Movie;
import com.example.mywatchlist.utils.SharedPrefManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment implements MovieAdapter.OnMovieClickListener {

    private RecyclerView rvRecentMovies;
    private MovieAdapter movieAdapter;
    private List<Movie> movieList;
    private TextView tvWelcome, tvStats, tvTotalMovies, tvCompleted, tvAvgRating;
    private CardView btnBrowseMovies, btnMyWatchlist;
    private SharedPrefManager sharedPrefManager;

    // Tambah variabel untuk cek fragment state
    private boolean isFragmentVisible = false;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sharedPrefManager = SharedPrefManager.getInstance(requireContext());

        initViews(view);
        setupRecyclerView();
        loadUserData();
        loadPopularMovies();
        setupClickListeners();
    }

    @Override
    public void onResume() {
        super.onResume();
        isFragmentVisible = true;
        loadUserData(); // Refresh data saat kembali ke fragment
    }

    @Override
    public void onPause() {
        super.onPause();
        isFragmentVisible = false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        isFragmentVisible = false;
        // Clean up references
        rvRecentMovies = null;
        tvWelcome = null;
        tvStats = null;
        tvTotalMovies = null;
        tvCompleted = null;
        tvAvgRating = null;
        btnBrowseMovies = null;
        btnMyWatchlist = null;
    }

    private void initViews(View view) {
        rvRecentMovies = view.findViewById(R.id.rvRecentMovies);
        tvWelcome = view.findViewById(R.id.tvWelcome);
        tvStats = view.findViewById(R.id.tvStats);
        tvTotalMovies = view.findViewById(R.id.tvTotalMovies);
        tvCompleted = view.findViewById(R.id.tvCompleted);
        tvAvgRating = view.findViewById(R.id.tvAvgRating);

        btnBrowseMovies = view.findViewById(R.id.btnBrowseMovies);
        btnMyWatchlist = view.findViewById(R.id.btnMyWatchlist);

        movieList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        movieAdapter = new MovieAdapter(movieList, this);
        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), 2);
        rvRecentMovies.setLayoutManager(layoutManager);
        rvRecentMovies.setAdapter(movieAdapter);
    }

    private void loadUserData() {
        if (!isFragmentVisible || getContext() == null) return;

        if (sharedPrefManager.isLoggedIn()) {
            String userName = sharedPrefManager.getUserName();
            tvWelcome.setText("Welcome back, " + userName + "!");
        } else {
            tvWelcome.setText("Welcome to MyWatchlist!");
        }

        loadWatchlistStats();
    }

    private void loadWatchlistStats() {
        if (!isFragmentVisible || getContext() == null) return;

        if (sharedPrefManager.isLoggedIn()) {
            ApiService apiService = ApiClient.getClient(requireContext()).create(ApiService.class);
            Call<List<com.example.mywatchlist.model.WatchlistItem>> call = apiService.getMyWatchlist();

            call.enqueue(new Callback<List<com.example.mywatchlist.model.WatchlistItem>>() {
                @Override
                public void onResponse(Call<List<com.example.mywatchlist.model.WatchlistItem>> call,
                                       Response<List<com.example.mywatchlist.model.WatchlistItem>> response) {
                    // Cek fragment masih terpasang
                    if (!isFragmentVisible || getActivity() == null) return;

                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (response.isSuccessful() && response.body() != null) {
                                int totalMovies = response.body().size();
                                tvStats.setText(totalMovies + " movies in your watchlist");
                                tvTotalMovies.setText(String.valueOf(totalMovies));
                            }
                        }
                    });
                }

                @Override
                public void onFailure(Call<List<com.example.mywatchlist.model.WatchlistItem>> call, Throwable t) {
                    // Silent failure for stats
                }
            });
        } else {
            tvStats.setText("Login to track your movies");
        }
    }

    private void loadPopularMovies() {
        if (!isFragmentVisible || getContext() == null) return;

        ApiService apiService = ApiClient.getClient(requireContext()).create(ApiService.class);
        Call<ApiService.MovieResponse> call = apiService.getPopularMovies();

        call.enqueue(new Callback<ApiService.MovieResponse>() {
            @Override
            public void onResponse(Call<ApiService.MovieResponse> call,
                                   Response<ApiService.MovieResponse> response) {
                // Cek fragment masih terpasang
                if (!isFragmentVisible || getActivity() == null) return;

                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (response.isSuccessful() && response.body() != null) {
                            movieList.clear();
                            movieList.addAll(response.body().getMovies());
                            movieAdapter.notifyDataSetChanged();
                        } else {
                            showToast("Failed to load movies");
                        }
                    }
                });
            }

            @Override
            public void onFailure(Call<ApiService.MovieResponse> call, Throwable t) {
                // Cek fragment masih terpasang
                if (!isFragmentVisible || getActivity() == null) return;

                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        showToast("Error: " + t.getMessage());
                    }
                });
            }
        });
    }

    private void setupClickListeners() {
        // Browse Movies Card
        btnBrowseMovies.setOnClickListener(v -> {
            if (getActivity() == null) return;
            Intent intent = new Intent(getActivity(), MovieListActivity.class);
            startActivity(intent);
        });

        // My Watchlist Card
        btnMyWatchlist.setOnClickListener(v -> {
            if (getActivity() == null) return;

            if (sharedPrefManager.isLoggedIn()) {
                Intent intent = new Intent(getActivity(), WatchlistActivity.class);
                startActivity(intent);
            } else {
                showToast("Please login to view your watchlist");
            }
        });
    }

    @Override
    public void onMovieClick(Movie movie) {
        if (getActivity() == null) return;

        Intent intent = new Intent(getActivity(), com.example.mywatchlist.activity.MovieDetailActivity.class);
        intent.putExtra("movie_id", movie.getTmdbId());
        intent.putExtra("movie_title", movie.getTitle());
        intent.putExtra("movie_poster", movie.getPosterPath());
        startActivity(intent);
    }

    // Helper method untuk show Toast dengan safety check
    private void showToast(String message) {
        if (isFragmentVisible && getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }
}