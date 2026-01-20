package com.example.mywatchlist.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.mywatchlist.R;
import com.example.mywatchlist.adapter.WatchlistAdapter;
import com.example.mywatchlist.api.ApiClient;
import com.example.mywatchlist.api.ApiService;
import com.example.mywatchlist.model.WatchlistItem;
import com.example.mywatchlist.utils.SharedPrefManager;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WatchlistActivity extends AppCompatActivity
        implements WatchlistAdapter.OnWatchlistClickListener {

    private RecyclerView recyclerView;
    private WatchlistAdapter adapter;
    private List<WatchlistItem> watchlistItems;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private View emptyState;
    private Button btnBrowseMovies;
    private TabLayout tabLayout;
    private SharedPrefManager sharedPrefManager;

    private String currentStatus = "all"; // all, plan_to_watch, watching, completed, dropped

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_watchlist);

        sharedPrefManager = SharedPrefManager.getInstance(this);

        // Check login
        if (!sharedPrefManager.isLoggedIn()) {
            goToLogin();
            return;
        }

        initViews();
        setupTabs();
        setupRecyclerView();
        loadWatchlist();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.rvWatchlist);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        progressBar = findViewById(R.id.progressBar);
        emptyState = findViewById(R.id.emptyState);
        btnBrowseMovies = findViewById(R.id.btnBrowseMovies);
        tabLayout = findViewById(R.id.tabLayout);

        watchlistItems = new ArrayList<>();

        // Setup swipe to refresh
        swipeRefreshLayout.setOnRefreshListener(this::loadWatchlist);

        // Browse movies button
        btnBrowseMovies.setOnClickListener(v -> {
            // INTENT EXPLICIT ke MovieListActivity
            Intent intent = new Intent(WatchlistActivity.this, MovieListActivity.class);
            startActivity(intent);
        });
    }

    private void setupTabs() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0: currentStatus = "all"; break;
                    case 1: currentStatus = "plan_to_watch"; break;
                    case 2: currentStatus = "watching"; break;
                    case 3: currentStatus = "completed"; break;
                }
                loadWatchlist();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupRecyclerView() {
        adapter = new WatchlistAdapter(watchlistItems, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void loadWatchlist() {
        progressBar.setVisibility(View.VISIBLE);
        emptyState.setVisibility(View.GONE);

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        Call<List<WatchlistItem>> call;

        if (currentStatus.equals("all")) {
            call = apiService.getMyWatchlist();
        } else {
            call = apiService.getWatchlistByStatus(currentStatus);
        }

        call.enqueue(new Callback<List<WatchlistItem>>() {
            @Override
            public void onResponse(Call<List<WatchlistItem>> call,
                                   Response<List<WatchlistItem>> response) {
                swipeRefreshLayout.setRefreshing(false);
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    watchlistItems.clear();
                    watchlistItems.addAll(response.body());
                    adapter.notifyDataSetChanged();

                    if (watchlistItems.isEmpty()) {
                        emptyState.setVisibility(View.VISIBLE);
                    } else {
                        emptyState.setVisibility(View.GONE);
                    }
                } else {
                    Toast.makeText(WatchlistActivity.this,
                            "Failed to load watchlist", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<WatchlistItem>> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                progressBar.setVisibility(View.GONE);
                Toast.makeText(WatchlistActivity.this,
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleWatchlistResponse(Response<ApiService.WatchlistResponse> response) {
        swipeRefreshLayout.setRefreshing(false);
        progressBar.setVisibility(View.GONE);

        if (response.isSuccessful() && response.body() != null) {
            List<WatchlistItem> items = response.body().getWatchlists();
            updateWatchlistItems(items);
        } else {
            Toast.makeText(WatchlistActivity.this,
                    "Failed to load watchlist", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleStatusResponse(Response<List<WatchlistItem>> response) {
        swipeRefreshLayout.setRefreshing(false);
        progressBar.setVisibility(View.GONE);

        if (response.isSuccessful() && response.body() != null) {
            List<WatchlistItem> items = response.body();
            updateWatchlistItems(items);
        } else {
            Toast.makeText(WatchlistActivity.this,
                    "Failed to load watchlist", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleWatchlistFailure(Throwable t) {
        swipeRefreshLayout.setRefreshing(false);
        progressBar.setVisibility(View.GONE);
        Toast.makeText(WatchlistActivity.this,
                "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
    }

    private void updateWatchlistItems(List<WatchlistItem> items) {
        watchlistItems.clear();
        if (items != null) {
            watchlistItems.addAll(items);
        }

        adapter.notifyDataSetChanged();

        // Show empty state if no items
        if (watchlistItems.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
        } else {
            emptyState.setVisibility(View.GONE);
        }
    }

    @Override
    public void onWatchlistClick(WatchlistItem item) {
        // INTENT EXPLICIT ke MovieDetailActivity
        Intent intent = new Intent(WatchlistActivity.this, MovieDetailActivity.class);
        intent.putExtra("movie_id", item.getMovie().getTmdbId());
        intent.putExtra("movie_title", item.getMovie().getTitle());
        intent.putExtra("watchlist_id", item.getId());
        startActivity(intent);
    }

    @Override
    public void onWatchlistDelete(WatchlistItem item) {
        deleteWatchlistItem(item);
    }

    @Override
    public void onWatchlistShare(WatchlistItem item) {
        // INTENT IMPLICIT untuk share
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        String shareText = "I'm watching: " + item.getMovie().getTitle() +
                " - Status: " + item.getStatusText();
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

        Intent chooser = Intent.createChooser(shareIntent, "Share via");
        if (shareIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(chooser);
        }
    }

    private void deleteWatchlistItem(WatchlistItem item) {
        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        Call<Void> call = apiService.removeFromWatchlist(item.getId());

        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    // Remove from list
                    int position = watchlistItems.indexOf(item);
                    watchlistItems.remove(position);
                    adapter.notifyItemRemoved(position);

                    Toast.makeText(WatchlistActivity.this,
                            "Removed from watchlist", Toast.LENGTH_SHORT).show();

                    // Show empty state if list is now empty
                    if (watchlistItems.isEmpty()) {
                        emptyState.setVisibility(View.VISIBLE);
                    }
                } else {
                    Toast.makeText(WatchlistActivity.this,
                            "Failed to remove", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(WatchlistActivity.this,
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when coming back from detail
        loadWatchlist();
    }
}