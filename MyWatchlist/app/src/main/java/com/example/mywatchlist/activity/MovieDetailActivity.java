package com.example.mywatchlist.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.mywatchlist.R;
import com.example.mywatchlist.api.ApiClient;
import com.example.mywatchlist.api.ApiService;
import com.example.mywatchlist.model.Movie;
import com.example.mywatchlist.utils.SharedPrefManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieDetailActivity extends AppCompatActivity {

    private ImageView ivPoster, ivBackdrop;
    private TextView tvTitle, tvOverview, tvReleaseDate, tvRating;
    private RatingBar ratingBar;
    private Button btnAddWatchlist, btnShare, btnWatchTrailer;
    private SharedPrefManager sharedPrefManager;

    private int tmdbId;
    private String movieTitle;
    private Movie movie;
    private boolean isInWatchlist = false;
    private int watchlistId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        sharedPrefManager = SharedPrefManager.getInstance(this);

        // Get data from Intent
        tmdbId = getIntent().getIntExtra("movie_id", 0);
        movieTitle = getIntent().getStringExtra("movie_title");
        String posterPath = getIntent().getStringExtra("movie_poster");

        initViews();
        loadMovieDetails();

        // INTENT IMPLICIT: Share movie
        btnShare.setOnClickListener(v -> shareMovie());

        // INTENT IMPLICIT: Watch trailer (search on YouTube)
        btnWatchTrailer.setOnClickListener(v -> watchTrailer());

        // CRUD Operation: Add to Watchlist
        btnAddWatchlist.setOnClickListener(v -> {
            if (isInWatchlist) {
                removeFromWatchlist();
            } else {
                addToWatchlist();
            }
        });

        checkIfInWatchlist();
    }

    private void initViews() {
        ivPoster = findViewById(R.id.ivPoster);
        ivBackdrop = findViewById(R.id.ivBackdrop);
        tvTitle = findViewById(R.id.tvTitle);
        tvOverview = findViewById(R.id.tvOverview);
        tvReleaseDate = findViewById(R.id.tvReleaseDate);
        tvRating = findViewById(R.id.tvRating);
        ratingBar = findViewById(R.id.ratingBar);
        btnAddWatchlist = findViewById(R.id.btnAddWatchlist);
        btnShare = findViewById(R.id.btnShare);
        btnWatchTrailer = findViewById(R.id.btnWatchTrailer);

        tvTitle.setText(movieTitle);
    }

    private void loadMovieDetails() {
        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        Call<Movie> call = apiService.getMovieDetails(tmdbId);

        call.enqueue(new Callback<Movie>() {
            @Override
            public void onResponse(Call<Movie> call, Response<Movie> response) {
                if (response.isSuccessful() && response.body() != null) {
                    movie = response.body();
                    displayMovieDetails();
                }
            }

            @Override
            public void onFailure(Call<Movie> call, Throwable t) {
                Toast.makeText(MovieDetailActivity.this, "Error loading details", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayMovieDetails() {
        if (movie == null) return;

        tvTitle.setText(movie.getTitle());
        tvOverview.setText(movie.getOverview());
        tvReleaseDate.setText("Release: " + movie.getReleaseDate());
        tvRating.setText(String.format("Rating: %.1f/10", movie.getVoteAverage()));
        ratingBar.setRating((float) (movie.getVoteAverage() / 2));

        // Load images with Glide
        Glide.with(this)
                .load(movie.getPosterPath())
                .placeholder(R.drawable.placeholder_poster)
                .into(ivPoster);

        Glide.with(this)
                .load(movie.getBackdropPath())
                .placeholder(R.drawable.placeholder_backdrop)
                .into(ivBackdrop);
    }

    private void checkIfInWatchlist() {
        // Implement checking if movie is already in user's watchlist
        // You would need to get user's watchlist and check if this movie exists
    }

    // CRUD: CREATE - Add to Watchlist
    private void addToWatchlist() {
        if (!sharedPrefManager.isLoggedIn()) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        ApiService.WatchlistRequest request = new ApiService.WatchlistRequest(
                tmdbId,
                movieTitle,
                "plan_to_watch",
                0.0f,
                ""
        );

        Call<com.example.mywatchlist.model.WatchlistItem> call = apiService.addToWatchlist(request);
        call.enqueue(new Callback<com.example.mywatchlist.model.WatchlistItem>() {
            @Override
            public void onResponse(Call<com.example.mywatchlist.model.WatchlistItem> call,
                                   Response<com.example.mywatchlist.model.WatchlistItem> response) {
                if (response.isSuccessful()) {
                    isInWatchlist = true;
                    watchlistId = response.body().getId();
                    btnAddWatchlist.setText("Remove from Watchlist");
                    Toast.makeText(MovieDetailActivity.this, "Added to watchlist!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MovieDetailActivity.this, "Failed to add", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<com.example.mywatchlist.model.WatchlistItem> call, Throwable t) {
                Toast.makeText(MovieDetailActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // CRUD: DELETE - Remove from Watchlist
    private void removeFromWatchlist() {
        if (watchlistId == -1) return;

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        Call<Void> call = apiService.removeFromWatchlist(watchlistId);

        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    isInWatchlist = false;
                    watchlistId = -1;
                    btnAddWatchlist.setText("Add to Watchlist");
                    Toast.makeText(MovieDetailActivity.this, "Removed from watchlist", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(MovieDetailActivity.this, "Error removing", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // INTENT IMPLICIT: Share movie
    private void shareMovie() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        String shareText = "Check out this movie: " + movieTitle + "\n\n" +
                (movie != null ? movie.getOverview() : "");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

        // Create chooser dialog
        Intent chooser = Intent.createChooser(shareIntent, "Share via");
        if (shareIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(chooser);
        }
    }

    // INTENT IMPLICIT: Watch trailer on YouTube
    private void watchTrailer() {
        String searchQuery = movieTitle + " trailer";
        String encodedQuery = Uri.encode(searchQuery);
        Uri uri = Uri.parse("https://www.youtube.com/results?search_query=" + encodedQuery);

        Intent intent = new Intent(Intent.ACTION_VIEW, uri);

        // Check if YouTube app is available
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            // Fallback to browser
            intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.youtube.com"));
            startActivity(intent);
        }
    }
}