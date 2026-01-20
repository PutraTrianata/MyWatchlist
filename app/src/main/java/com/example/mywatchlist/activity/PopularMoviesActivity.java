package com.example.mywatchlist.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mywatchlist.R;
import com.example.mywatchlist.adapter.MovieAdapter;
import com.example.mywatchlist.api.TMDbService;
import com.example.mywatchlist.model.Movie;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class PopularMoviesActivity extends AppCompatActivity implements MovieAdapter.OnMovieClickListener {

    private RecyclerView rvPopularMovies;
    private MovieAdapter movieAdapter;
    private List<Movie> movieList;
    private ProgressBar progressBar, loadMoreProgress;
    private GridLayoutManager gridLayoutManager;

    private int currentPage = 1;
    private boolean isLoading = false;
    private int totalPages = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_popular_movies);

        initViews();
        setupRecyclerView();
        loadPopularMovies(currentPage);
    }

    private void initViews() {
        rvPopularMovies = findViewById(R.id.rvPopularMovies);
        progressBar = findViewById(R.id.progressBar);
        loadMoreProgress = findViewById(R.id.loadMoreProgress);
        movieList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        movieAdapter = new MovieAdapter(movieList, this);
        gridLayoutManager = new GridLayoutManager(this, 2);
        rvPopularMovies.setLayoutManager(gridLayoutManager);
        rvPopularMovies.setAdapter(movieAdapter);

        rvPopularMovies.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                int visibleItemCount = gridLayoutManager.getChildCount();
                int totalItemCount = gridLayoutManager.getItemCount();
                int firstVisibleItemPosition = gridLayoutManager.findFirstVisibleItemPosition();

                if (!isLoading && (visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                        && firstVisibleItemPosition >= 0 && currentPage < totalPages) {
                    loadPopularMovies(++currentPage);
                }
            }
        });
    }

    private void loadPopularMovies(int page) {
        isLoading = true;
        if (page == 1) {
            progressBar.setVisibility(View.VISIBLE);
        } else {
            loadMoreProgress.setVisibility(View.VISIBLE);
        }

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(TMDbService.TMDB_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        TMDbService tmdbService = retrofit.create(TMDbService.class);

        tmdbService.getPopularMovies(TMDbService.API_KEY, "en-US", page).enqueue(new Callback<TMDbService.TMDBResponse>() {
            @Override
            public void onResponse(Call<TMDbService.TMDBResponse> call, Response<TMDbService.TMDBResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<TMDbService.MovieResult> results = response.body().getResults();
                    if (results != null) {
                        for (TMDbService.MovieResult result : results) {
                            Movie movie = new Movie();
                            movie.setTmdbId(result.getId());
                            movie.setTitle(result.getTitle());
                            movie.setPosterPath(result.getPosterPath());
                            movie.setVoteAverage(result.getVoteAverage());
                            movieList.add(movie);
                        }
                        movieAdapter.notifyDataSetChanged();
                        totalPages = response.body().getTotalPages();
                    }
                } else {
                    showToast("Failed to fetch movies");
                }
                hideLoadingIndicators();
            }

            @Override
            public void onFailure(Call<TMDbService.TMDBResponse> call, Throwable t) {
                showToast("Error: " + t.getMessage());
                hideLoadingIndicators();
            }
        });
    }

    private void hideLoadingIndicators() {
        isLoading = false;
        progressBar.setVisibility(View.GONE);
        loadMoreProgress.setVisibility(View.GONE);
    }

    @Override
    public void onMovieClick(Movie movie) {
        Intent intent = new Intent(this, MovieDetailActivity.class);
        intent.putExtra("movie_id", movie.getTmdbId());
        startActivity(intent);
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
