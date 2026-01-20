package com.example.mywatchlist.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mywatchlist.R;
import com.example.mywatchlist.activity.MovieDetailActivity;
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

public class SearchFragment extends Fragment implements MovieAdapter.OnMovieClickListener {

    private EditText etSearch;
    private ImageButton btnSearch;
    private RecyclerView rvSearchResults;
    private MovieAdapter movieAdapter;
    private List<Movie> movieList;
    private ProgressBar progressBar;
    private TextView tvEmptyState;

    public SearchFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupRecyclerView();
        setupSearchListeners();

        Bundle args = getArguments();
        if (args != null && args.getBoolean("SHOW_POPULAR", false)) {
            loadPopularMovies();
        } else {
            // Optionally focus search bar if not loading popular movies
            etSearch.requestFocus();
        }
    }

    private void initViews(View view) {
        etSearch = view.findViewById(R.id.etSearch);
        btnSearch = view.findViewById(R.id.btnSearch);
        rvSearchResults = view.findViewById(R.id.rvSearchResults);
        progressBar = view.findViewById(R.id.progressBar);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        movieList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        movieAdapter = new MovieAdapter(movieList, this);
        rvSearchResults.setLayoutManager(new GridLayoutManager(getContext(), 2));
        rvSearchResults.setAdapter(movieAdapter);
    }

    private void setupSearchListeners() {
        btnSearch.setOnClickListener(v -> performSearch());

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch();
                return true;
            }
            return false;
        });
    }

    private void performSearch() {
        String query = etSearch.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(getContext(), "Please enter a search query", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        rvSearchResults.setVisibility(View.GONE);
        tvEmptyState.setVisibility(View.GONE);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(TMDbService.TMDB_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        TMDbService tmdbService = retrofit.create(TMDbService.class);

        tmdbService.searchMovies(TMDbService.API_KEY, "en-US", query, 1).enqueue(new Callback<TMDbService.TMDBResponse>() {
            @Override
            public void onResponse(Call<TMDbService.TMDBResponse> call, Response<TMDbService.TMDBResponse> response) {
                handleMovieResponse(response);
            }

            @Override
            public void onFailure(Call<TMDbService.TMDBResponse> call, Throwable t) {
                handleFailure(t);
            }
        });
    }

    private void loadPopularMovies() {
        progressBar.setVisibility(View.VISIBLE);
        rvSearchResults.setVisibility(View.GONE);
        tvEmptyState.setVisibility(View.GONE);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(TMDbService.TMDB_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        TMDbService tmdbService = retrofit.create(TMDbService.class);

        tmdbService.getPopularMovies(TMDbService.API_KEY, "en-US", 1).enqueue(new Callback<TMDbService.TMDBResponse>() {
            @Override
            public void onResponse(Call<TMDbService.TMDBResponse> call, Response<TMDbService.TMDBResponse> response) {
                handleMovieResponse(response);
            }

            @Override
            public void onFailure(Call<TMDbService.TMDBResponse> call, Throwable t) {
                handleFailure(t);
            }
        });
    }

    private void handleMovieResponse(Response<TMDbService.TMDBResponse> response) {
        progressBar.setVisibility(View.GONE);
        if (response.isSuccessful() && response.body() != null && response.body().getResults() != null && !response.body().getResults().isEmpty()) {
            List<TMDbService.MovieResult> results = response.body().getResults();
            movieList.clear();
            for (TMDbService.MovieResult result : results) {
                Movie movie = new Movie();
                movie.setTmdbId(result.getId());
                movie.setTitle(result.getTitle());
                movie.setPosterPath(result.getPosterPath());
                movie.setBackdropPath(result.getBackdropPath());
                movie.setOverview(result.getOverview());
                movie.setReleaseDate(result.getReleaseDate());
                movie.setVoteAverage(result.getVoteAverage());
                movieList.add(movie);
            }
            movieAdapter.notifyDataSetChanged();
            rvSearchResults.setVisibility(View.VISIBLE);
        } else {
            movieList.clear();
            movieAdapter.notifyDataSetChanged();
            tvEmptyState.setVisibility(View.VISIBLE);
        }
    }

    private void handleFailure(Throwable t) {
        progressBar.setVisibility(View.GONE);
        tvEmptyState.setVisibility(View.VISIBLE);
        Toast.makeText(getContext(), "Request failed: " + t.getMessage(), Toast.LENGTH_LONG).show();
    }

    @Override
    public void onMovieClick(Movie movie) {
        Intent intent = new Intent(getActivity(), MovieDetailActivity.class);
        intent.putExtra("movie_id", movie.getTmdbId());
        intent.putExtra("movie_title", movie.getTitle());
        intent.putExtra("movie_poster", movie.getPosterPath());
        startActivity(intent);
    }
}
