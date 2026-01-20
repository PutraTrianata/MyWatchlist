package com.example.mywatchlist.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.example.mywatchlist.R;
import com.example.mywatchlist.activity.MovieDetailActivity;
import com.example.mywatchlist.activity.PopularMoviesActivity;
import com.example.mywatchlist.api.ApiClient;
import com.example.mywatchlist.api.ApiService;
import com.example.mywatchlist.api.TMDbService;
import com.example.mywatchlist.model.Movie;
import com.example.mywatchlist.utils.SharedPrefManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class HomeFragment extends Fragment {

    private TextView tvWelcome, tvStats, tvTotalMovies, tvCompleted, tvAvgRating;
    private CardView btnBrowseMovies, btnMyWatchlist;
    private Button btnViewMore;
    private SharedPrefManager sharedPrefManager;

    // Featured Movies Views
    private CardView[] cvFeatured = new CardView[4];
    private ImageView[] ivFeatured = new ImageView[4];
    private TextView[] tvFeaturedTitle = new TextView[4];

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
        isFragmentVisible = true;
        sharedPrefManager = SharedPrefManager.getInstance(requireContext());

        initViews(view);
        loadUserData();
        setupClickListeners();
    }

    @Override
    public void onResume() {
        super.onResume();
        isFragmentVisible = true;
        loadUserData();
        loadPopularMovies();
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
    }

    private void initViews(View view) {
        tvWelcome = view.findViewById(R.id.tvWelcome);
        tvStats = view.findViewById(R.id.tvStats);
        tvTotalMovies = view.findViewById(R.id.tvTotalMovies);
        tvCompleted = view.findViewById(R.id.tvCompleted);
        tvAvgRating = view.findViewById(R.id.tvAvgRating);
        btnBrowseMovies = view.findViewById(R.id.btnBrowseMovies);
        btnMyWatchlist = view.findViewById(R.id.btnMyWatchlist);
        btnViewMore = view.findViewById(R.id.btnViewMore);

        // Init Featured Views
        cvFeatured[0] = view.findViewById(R.id.cvFeatured1);
        cvFeatured[1] = view.findViewById(R.id.cvFeatured2);
        cvFeatured[2] = view.findViewById(R.id.cvFeatured3);
        cvFeatured[3] = view.findViewById(R.id.cvFeatured4);

        ivFeatured[0] = view.findViewById(R.id.ivFeatured1);
        ivFeatured[1] = view.findViewById(R.id.ivFeatured2);
        ivFeatured[2] = view.findViewById(R.id.ivFeatured3);
        ivFeatured[3] = view.findViewById(R.id.ivFeatured4);

        tvFeaturedTitle[0] = view.findViewById(R.id.tvFeaturedTitle1);
        tvFeaturedTitle[1] = view.findViewById(R.id.tvFeaturedTitle2);
        tvFeaturedTitle[2] = view.findViewById(R.id.tvFeaturedTitle3);
        tvFeaturedTitle[3] = view.findViewById(R.id.tvFeaturedTitle4);
    }

    private void loadUserData() {
        if (!isFragmentVisible || getContext() == null) return;
        if (sharedPrefManager.isLoggedIn()) {
            tvWelcome.setText("Welcome back, " + sharedPrefManager.getUserName() + "!");
        } else {
            tvWelcome.setText("Welcome to MyWatchlist!");
        }
        loadWatchlistStats();
    }

    private void loadWatchlistStats() {
        if (!isFragmentVisible || getContext() == null || !sharedPrefManager.isLoggedIn()) {
            tvStats.setText("Login to track your movies");
            return;
        }

        ApiService apiService = ApiClient.getClient(requireContext()).create(ApiService.class);
        apiService.getMyWatchlist().enqueue(new Callback<List<com.example.mywatchlist.model.WatchlistItem>>() {
            @Override
            public void onResponse(Call<List<com.example.mywatchlist.model.WatchlistItem>> call, Response<List<com.example.mywatchlist.model.WatchlistItem>> response) {
                if (isFragmentVisible && response.isSuccessful() && response.body() != null) {
                    int total = response.body().size();
                    tvStats.setText(total + " movies in your watchlist");
                    tvTotalMovies.setText("Total: " + total);
                    
                    int completed = 0;
                    float totalRating = 0;
                    int ratedCount = 0;
                    for (com.example.mywatchlist.model.WatchlistItem item : response.body()) {
                        if ("completed".equalsIgnoreCase(item.getStatus())) completed++;
                        if (item.getUserRating() != null && item.getUserRating() > 0) {
                            totalRating += item.getUserRating();
                            ratedCount++;
                        }
                    }
                    tvCompleted.setText("Completed: " + completed);
                    tvAvgRating.setText("Avg Rating: " + (ratedCount > 0 ? String.format("%.1f", totalRating/ratedCount) : "0"));
                }
            }
            @Override
            public void onFailure(Call<List<com.example.mywatchlist.model.WatchlistItem>> call, Throwable t) {}
        });
    }

    private void loadPopularMovies() {
        if (!isFragmentVisible || getContext() == null) return;

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(TMDbService.TMDB_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        TMDbService tmdbService = retrofit.create(TMDbService.class);

        tmdbService.getPopularMovies(TMDbService.API_KEY, "en-US", 1).enqueue(new Callback<TMDbService.TMDBResponse>() {
            @Override
            public void onResponse(Call<TMDbService.TMDBResponse> call, Response<TMDbService.TMDBResponse> response) {
                if (isFragmentVisible && response.isSuccessful() && response.body() != null) {
                    List<TMDbService.MovieResult> results = response.body().getResults();
                    if (results != null && !results.isEmpty()) {
                        displayFeaturedMovies(results);
                    }
                }
            }

            @Override
            public void onFailure(Call<TMDbService.TMDBResponse> call, Throwable t) {
                showToast("Error fetching popular movies: " + t.getMessage());
            }
        });
    }

    private void displayFeaturedMovies(List<TMDbService.MovieResult> movies) {
        if (getContext() == null) return;
        for (int i = 0; i < 4 && i < movies.size(); i++) {
            TMDbService.MovieResult movieResult = movies.get(i);
            cvFeatured[i].setVisibility(View.VISIBLE);
            tvFeaturedTitle[i].setText(movieResult.getTitle());
            
            Glide.with(requireContext())
                .load(TMDbService.TMDB_IMAGE_URL + movieResult.getPosterPath())
                .placeholder(R.drawable.placeholder_poster)
                .into(ivFeatured[i]);

            cvFeatured[i].setOnClickListener(v -> {
                Movie movie = new Movie();
                movie.setTmdbId(movieResult.getId());
                movie.setTitle(movieResult.getTitle());
                movie.setPosterPath(movieResult.getPosterPath());
                onMovieClick(movie);
            });
        }
    }

    private void setupClickListeners() {
        btnBrowseMovies.setOnClickListener(v -> {
            BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
            bottomNav.setSelectedItemId(R.id.nav_search);

            FragmentTransaction ft = getParentFragmentManager().beginTransaction();
            ft.replace(R.id.fragment_container, new SearchFragment());
            ft.commit();
        });
        
        btnMyWatchlist.setOnClickListener(v -> {
            if (sharedPrefManager.isLoggedIn()) {
                BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
                bottomNav.setSelectedItemId(R.id.nav_watchlist);
                
                FragmentTransaction ft = getParentFragmentManager().beginTransaction();
                ft.replace(R.id.fragment_container, new WatchlistFragment());
                ft.commit();
            } else {
                showToast("Please login to view your watchlist");
            }
        });

        btnViewMore.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), PopularMoviesActivity.class);
            startActivity(intent);
        });
    }

    public void onMovieClick(Movie movie) {
        Intent intent = new Intent(getActivity(), MovieDetailActivity.class);
        intent.putExtra("movie_id", movie.getTmdbId());
        intent.putExtra("movie_title", movie.getTitle());
        intent.putExtra("movie_poster", movie.getPosterPath());
        startActivity(intent);
    }

    private void showToast(String message) {
        if (isFragmentVisible && getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }
}
