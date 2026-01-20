package com.example.mywatchlist.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.mywatchlist.R;
import com.example.mywatchlist.api.ApiClient;
import com.example.mywatchlist.api.AuthApiService;
import com.example.mywatchlist.api.TMDbApiClient;
import com.example.mywatchlist.api.TMDbApiService;
import com.example.mywatchlist.model.Movie;
import com.example.mywatchlist.model.WatchlistItem;
import com.example.mywatchlist.utils.SharedPrefManager;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieDetailActivity extends AppCompatActivity {

    private ImageView ivPoster, ivBackdrop;
    private TextView tvTitle, tvOverview, tvReleaseDate, tvRating;
    private Button btnAddWatchlist, btnShare, btnWatchTrailer, btnRemoveWatchlist;

    // UI Components for updating watchlist
    private View layoutUpdateWatchlist;
    private EditText etMyRating;
    private RadioGroup rgStatus;
    private RadioButton rbPlanToWatch, rbCompleted;
    private EditText etNotes;

    private SharedPrefManager sharedPrefManager;

    private int tmdbId;
    private Movie movie;
    private WatchlistItem currentWatchlistItem;
    private boolean isWatchlistItemChanged = false;
    private final String TMDB_API_KEY = "be5d634d670ae141b8350baa09c7e737";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        sharedPrefManager = SharedPrefManager.getInstance(this);

        initViews();
        setupClickListeners();

        // --- FINAL, CORRECT LOGIC ---
        int movieIdFromIntent = getIntent().getIntExtra("movie_id", -1);
        WatchlistItem watchlistItemFromIntent = getIntent().getParcelableExtra("watchlist_item");

        // CASE 1: Coming from the Watchlist screen. We already have the item data.
        if (watchlistItemFromIntent != null) {
            currentWatchlistItem = watchlistItemFromIntent;

            if (currentWatchlistItem.getMovie() != null) {
                tmdbId = currentWatchlistItem.getMovie().getTmdbId();
            } else {
                tmdbId = currentWatchlistItem.getTmdbId(); // Fallback
            }

            if (tmdbId > 0) {
                loadMovieDetails(); // Fetch fresh movie details (poster, etc.)
                updateUiForWatchlistState(true); // Use the passed item to populate UI immediately.
            } else {
                Toast.makeText(this, "Invalid Movie ID in Watchlist Item", Toast.LENGTH_SHORT).show();
                finish();
            }

        // CASE 2: Coming from Search/Popular. We only have an ID.
        } else if (movieIdFromIntent != -1) {
            tmdbId = movieIdFromIntent;
            loadMovieDetails(); // Fetch movie details
            checkWatchlistStatus(); // Check OUR server for the watchlist status.

        // CASE 3: Error state.
        } else {
            Toast.makeText(this, "Movie not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        ivPoster = findViewById(R.id.ivPoster);
        ivBackdrop = findViewById(R.id.ivBackdrop);
        tvTitle = findViewById(R.id.tvTitle);
        tvOverview = findViewById(R.id.tvOverview);
        tvReleaseDate = findViewById(R.id.tvReleaseDate);
        tvRating = findViewById(R.id.tvRating);
        btnAddWatchlist = findViewById(R.id.btnAddWatchlist);
        btnShare = findViewById(R.id.btnShare);
        btnWatchTrailer = findViewById(R.id.btnWatchTrailer);
        btnRemoveWatchlist = findViewById(R.id.btnRemoveWatchlist);

        layoutUpdateWatchlist = findViewById(R.id.layoutUpdateWatchlist);
        etMyRating = findViewById(R.id.etMyRating);
        rgStatus = findViewById(R.id.rgStatus);
        rbPlanToWatch = findViewById(R.id.rbPlanToWatch);
        rbCompleted = findViewById(R.id.rbCompleted);
        etNotes = findViewById(R.id.etNotes);

        etMyRating.setFilters(new InputFilter[] { new InputFilter() {
            @Override
            public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                String newString = dest.toString().substring(0, dstart) + source.toString() + dest.toString().substring(dend);

                if (newString.equals(".")) {
                    return "0.";
                }

                if (newString.isEmpty()) {
                    return null;
                }

                try {
                    float input = Float.parseFloat(newString);
                    if (input < 0 || input > 10) {
                        return "";
                    }
                } catch (NumberFormatException e) {
                    // Not a valid float yet, ignore
                }

                int dotPos = newString.indexOf('.');
                if (dotPos >= 0) {
                    if (newString.length() - dotPos - 1 > 1) {
                        return "";
                    }
                }
                return null; // Accept the original replacement
            }
        }});
    }

    private void setupClickListeners() {
        btnShare.setOnClickListener(v -> shareMovie());
        btnWatchTrailer.setOnClickListener(v -> watchTrailer());
        btnAddWatchlist.setOnClickListener(v -> saveOrAddWatchlist());
        btnRemoveWatchlist.setOnClickListener(v -> removeFromWatchlist());
    }

    private void saveOrAddWatchlist() {
        if (currentWatchlistItem != null) {
            updateWatchlist();
        } else {
            addToWatchlist();
        }
    }

    private void loadMovieDetails() {
        TMDbApiService tmdbService = TMDbApiClient.getClient().create(TMDbApiService.class);
        tmdbService.getMovieDetails(tmdbId, TMDB_API_KEY).enqueue(new Callback<Movie>() {
            @Override
            public void onResponse(Call<Movie> call, Response<Movie> response) {
                if (response.isSuccessful() && response.body() != null) {
                    movie = response.body();
                    displayMovieDetails();
                }
            }

            @Override
            public void onFailure(Call<Movie> call, Throwable t) {
                Toast.makeText(MovieDetailActivity.this, "Failed to load movie details", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayMovieDetails() {
        tvTitle.setText(movie.getTitle());
        tvOverview.setText(movie.getOverview());
        tvReleaseDate.setText("Release: " + movie.getReleaseDate());
        tvRating.setText(String.format(Locale.US, "%.1f/10", movie.getVoteAverage()));

        Glide.with(this).load(movie.getPosterPath()).placeholder(R.drawable.placeholder_poster).into(ivPoster);
        Glide.with(this).load(movie.getBackdropPath()).placeholder(R.drawable.placeholder_backdrop).into(ivBackdrop);
    }

    private void checkWatchlistStatus() {
        if (!sharedPrefManager.isLoggedIn()) {
            layoutUpdateWatchlist.setVisibility(View.GONE);
            btnAddWatchlist.setText("Login to Add");
            return;
        }

        layoutUpdateWatchlist.setVisibility(View.VISIBLE);
        AuthApiService authService = ApiClient.getClient(this).create(AuthApiService.class);
        authService.getWatchlistItemByTmdbId(tmdbId).enqueue(new Callback<WatchlistItem>() {
            @Override
            public void onResponse(Call<WatchlistItem> call, Response<WatchlistItem> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentWatchlistItem = response.body();
                    updateUiForWatchlistState(true);
                } else {
                    currentWatchlistItem = null;
                    updateUiForWatchlistState(false);
                }
            }

            @Override
            public void onFailure(Call<WatchlistItem> call, Throwable t) {
                 updateUiForWatchlistState(false);
            }
        });
    }

    private void updateUiForWatchlistState(boolean isInWatchlist) {
        if (!sharedPrefManager.isLoggedIn()) {
            layoutUpdateWatchlist.setVisibility(View.GONE);
            return;
        }

        layoutUpdateWatchlist.setVisibility(View.VISIBLE);
        if (isInWatchlist && currentWatchlistItem != null) {
            btnAddWatchlist.setText("Save Changes");
            btnRemoveWatchlist.setVisibility(View.VISIBLE);

            if (currentWatchlistItem.getUserRating() != null && currentWatchlistItem.getUserRating() > 0) {
                etMyRating.setText(String.valueOf(currentWatchlistItem.getUserRating()));
            }
            etNotes.setText(currentWatchlistItem.getNotes());

            if ("completed".equals(currentWatchlistItem.getStatus())) {
                rbCompleted.setChecked(true);
            } else {
                rbPlanToWatch.setChecked(true);
            }
        } else {
            btnAddWatchlist.setText("Add to Watchlist");
            btnRemoveWatchlist.setVisibility(View.GONE);
            // Clear fields if not in watchlist
            etMyRating.setText("");
            etNotes.setText("");
            rbPlanToWatch.setChecked(true);
        }
    }

    private float getRatingFromInput() {
        String ratingText = etMyRating.getText().toString();
        if (TextUtils.isEmpty(ratingText)) {
            return 0; // Default to 0 if empty
        }
        try {
            float rating = Float.parseFloat(ratingText);
            if (rating < 0 || rating > 10) {
                Toast.makeText(this, "Rating must be between 0 and 10", Toast.LENGTH_SHORT).show();
                return -1; // Invalid flag
            }
            return rating;
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid rating format", Toast.LENGTH_SHORT).show();
            return -1; // Invalid flag
        }
    }

    private void addToWatchlist() {
        if (movie == null) {
             Toast.makeText(this, "Movie details not loaded yet.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!sharedPrefManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            return;
        }

        float rating = getRatingFromInput();
        if (rating == -1) return; // Stop if rating is invalid

        String status = rbCompleted.isChecked() ? "completed" : "plan_to_watch";
        String notes = etNotes.getText().toString();

        if ("completed".equals(status) && rating == 0) {
            Toast.makeText(this, "Please provide a rating for completed movies", Toast.LENGTH_SHORT).show();
            return;
        }

        AuthApiService.WatchlistRequest request = new AuthApiService.WatchlistRequest(tmdbId, movie.getTitle(), status, rating, notes);
        ApiClient.getClient(this).create(AuthApiService.class).addToWatchlist(request).enqueue(new Callback<WatchlistItem>() {
            @Override
            public void onResponse(Call<WatchlistItem> call, Response<WatchlistItem> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(MovieDetailActivity.this, "Added to watchlist!", Toast.LENGTH_SHORT).show();
                    currentWatchlistItem = response.body();
                    isWatchlistItemChanged = true;
                    updateUiForWatchlistState(true);
                } else {
                    Toast.makeText(MovieDetailActivity.this, "Failed to add", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<WatchlistItem> call, Throwable t) {
                Toast.makeText(MovieDetailActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateWatchlist() {
        if (currentWatchlistItem == null) return;

        float rating = getRatingFromInput();
        if (rating == -1) return; // Stop if rating is invalid

        String status = rbCompleted.isChecked() ? "completed" : "plan_to_watch";
        String notes = etNotes.getText().toString();

        if ("completed".equals(status) && rating == 0) {
            Toast.makeText(this, "Please provide a rating before marking as completed", Toast.LENGTH_LONG).show();
            return;
        }

        AuthApiService.UpdateWatchlistRequest request = new AuthApiService.UpdateWatchlistRequest(status, rating, notes, false);
        ApiClient.getClient(this).create(AuthApiService.class).updateWatchlist(currentWatchlistItem.getId(), request).enqueue(new Callback<WatchlistItem>() {
            @Override
            public void onResponse(Call<WatchlistItem> call, Response<WatchlistItem> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(MovieDetailActivity.this, "Watchlist saved!", Toast.LENGTH_SHORT).show();
                    currentWatchlistItem = response.body();
                    isWatchlistItemChanged = true;
                } else {
                    Toast.makeText(MovieDetailActivity.this, "Save failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<WatchlistItem> call, Throwable t) {
                Toast.makeText(MovieDetailActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void removeFromWatchlist() {
        if (currentWatchlistItem == null) return;

        ApiClient.getClient(this).create(AuthApiService.class).removeFromWatchlist(currentWatchlistItem.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MovieDetailActivity.this, "Removed from watchlist", Toast.LENGTH_SHORT).show();
                    currentWatchlistItem = null;
                    isWatchlistItemChanged = true;
                    updateUiForWatchlistState(false);
                } else {
                    Toast.makeText(MovieDetailActivity.this, "Error removing", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(MovieDetailActivity.this, "Error removing", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void shareMovie() {
        if (movie == null) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        String shareText = "Check out " + movie.getTitle() + " on MyWatchlist!";
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(shareIntent, "Share via"));
    }

    private void watchTrailer() {
        if (movie == null) return;
        Uri uri = Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(movie.getTitle() + " trailer"));
        startActivity(new Intent(Intent.ACTION_VIEW, uri));
    }

    @Override
    public void onBackPressed() {
        if (isWatchlistItemChanged) {
            Intent resultIntent = new Intent();
            resultIntent.putExtra("updated_item", currentWatchlistItem);
            setResult(RESULT_OK, resultIntent);
        }
        super.onBackPressed();
    }
}
