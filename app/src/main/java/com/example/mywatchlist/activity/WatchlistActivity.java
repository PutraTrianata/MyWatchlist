package com.example.mywatchlist.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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

    private String currentStatus = "all"; // all, plan_to_watch, completed

    private final ActivityResultLauncher<Intent> movieDetailLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    WatchlistItem updatedItem = result.getData().getParcelableExtra("updated_item");
                    if (updatedItem != null) {
                        updateWatchlistItem(updatedItem);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_watchlist);

        sharedPrefManager = SharedPrefManager.getInstance(this);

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

        swipeRefreshLayout.setOnRefreshListener(this::loadWatchlist);

        btnBrowseMovies.setOnClickListener(v -> {
            Intent intent = new Intent(WatchlistActivity.this, PopularMoviesActivity.class);
            startActivity(intent);
        });
    }

    private void setupTabs() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                // Menyesuaikan dengan status yang tersedia (Watching dihapus)
                switch (tab.getPosition()) {
                    case 0: currentStatus = "all"; break;
                    case 1: currentStatus = "plan_to_watch"; break;
                    case 2: currentStatus = "completed"; break;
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
            public void onResponse(Call<List<WatchlistItem>> call, Response<List<WatchlistItem>> response) {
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
                    Toast.makeText(WatchlistActivity.this, "Failed to load watchlist", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<WatchlistItem>> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                progressBar.setVisibility(View.GONE);
                Toast.makeText(WatchlistActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onWatchlistClick(WatchlistItem item) {
        Intent intent = new Intent(WatchlistActivity.this, MovieDetailActivity.class);
        intent.putExtra("watchlist_item", item);
        movieDetailLauncher.launch(intent);
    }

    private void updateWatchlistItem(WatchlistItem updatedItem) {
        for (int i = 0; i < watchlistItems.size(); i++) {
            if (watchlistItems.get(i).getId() == updatedItem.getId()) {
                watchlistItems.set(i, updatedItem);
                adapter.notifyItemChanged(i);
                break;
            }
        }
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
        // Check if user is still logged in, in case the session expired
        if (sharedPrefManager.isLoggedIn()) {
            loadWatchlist();
        }
    }
}
