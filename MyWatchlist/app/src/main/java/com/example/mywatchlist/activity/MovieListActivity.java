package com.example.mywatchlist.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.mywatchlist.R;
import com.example.mywatchlist.adapter.MovieAdapter;
import com.example.mywatchlist.api.ApiClient;
import com.example.mywatchlist.api.ApiService;
import com.example.mywatchlist.model.Movie;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieListActivity extends AppCompatActivity implements MovieAdapter.OnMovieClickListener {

    private RecyclerView recyclerView;
    private MovieAdapter adapter;
    private List<Movie> movieList;
    private SwipeRefreshLayout swipeRefreshLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_list);

        recyclerView = findViewById(R.id.recyclerViewMovies);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);

        movieList = new ArrayList<>();
        adapter = new MovieAdapter(movieList, this);

        // Grid layout dengan 2 kolom
        GridLayoutManager layoutManager = new GridLayoutManager(this, 2);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);

        // Load movies
        loadMovies();

        // Swipe to refresh
        swipeRefreshLayout.setOnRefreshListener(this::loadMovies);
    }

    private void loadMovies() {
        swipeRefreshLayout.setRefreshing(true);

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        Call<ApiService.MovieResponse> call = apiService.getPopularMovies();

        call.enqueue(new Callback<ApiService.MovieResponse>() {
            @Override
            public void onResponse(Call<ApiService.MovieResponse> call, Response<ApiService.MovieResponse> response) {
                swipeRefreshLayout.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    movieList.clear();
                    movieList.addAll(response.body().getMovies());
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(MovieListActivity.this, "Failed to load movies", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.MovieResponse> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                Toast.makeText(MovieListActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onMovieClick(Movie movie) {
        // INTENT EXPLICIT ke MovieDetailActivity
        Intent intent = new Intent(MovieListActivity.this, MovieDetailActivity.class);
        intent.putExtra("movie_id", movie.getTmdbId());
        intent.putExtra("movie_title", movie.getTitle());
        intent.putExtra("movie_poster", movie.getPosterPath());
        startActivity(intent);
    }
}