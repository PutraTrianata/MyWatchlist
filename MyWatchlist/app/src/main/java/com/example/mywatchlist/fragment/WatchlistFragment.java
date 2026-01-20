package com.example.mywatchlist.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.mywatchlist.R;
import com.example.mywatchlist.activity.LoginActivity; // TAMBAH IMPORT
import com.example.mywatchlist.activity.MovieListActivity;
import com.example.mywatchlist.adapter.WatchlistAdapter;
import com.example.mywatchlist.api.ApiClient;
import com.example.mywatchlist.api.ApiService;
import com.example.mywatchlist.model.WatchlistItem;
import com.example.mywatchlist.utils.SharedPrefManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WatchlistFragment extends Fragment implements WatchlistAdapter.OnWatchlistClickListener {

    private RecyclerView recyclerView;
    private WatchlistAdapter adapter;
    private List<WatchlistItem> watchlistItems;
    private SwipeRefreshLayout swipeRefreshLayout;
    private View emptyState;
    private Button btnBrowseMovies;
    private ChipGroup chipGroup;
    private Chip chipAll, chipPlanToWatch, chipWatching, chipCompleted;
    private SharedPrefManager sharedPrefManager;
    private View rootView; // TAMBAH INI untuk menyimpan root view

    private String currentStatus = "all";

    public WatchlistFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_watchlist, container, false);
        rootView = view; // SIMPAN ROOT VIEW
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sharedPrefManager = SharedPrefManager.getInstance(requireContext());

        // INISIALISASI VIEWS DULU
        initViews(view);

        if (!sharedPrefManager.isLoggedIn()) {
            showLoginPrompt();
            return;
        }

        setupRecyclerView();
        setupChips();
        loadWatchlist();
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.rvWatchlist);
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        emptyState = view.findViewById(R.id.emptyState);
        btnBrowseMovies = view.findViewById(R.id.btnBrowseMovies);
        chipGroup = view.findViewById(R.id.chipGroup);
        chipAll = view.findViewById(R.id.chipAll);
        chipPlanToWatch = view.findViewById(R.id.chipPlanToWatch);
        chipWatching = view.findViewById(R.id.chipWatching);
        chipCompleted = view.findViewById(R.id.chipCompleted);

        watchlistItems = new ArrayList<>();

        swipeRefreshLayout.setOnRefreshListener(this::loadWatchlist);

        btnBrowseMovies.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), MovieListActivity.class);
            startActivity(intent);
        });
    }

    private void setupChips() {
        chipAll.setOnClickListener(v -> {
            currentStatus = "all";
            loadWatchlist();
        });

        chipPlanToWatch.setOnClickListener(v -> {
            currentStatus = "plan_to_watch";
            loadWatchlist();
        });

        chipWatching.setOnClickListener(v -> {
            currentStatus = "watching";
            loadWatchlist();
        });

        chipCompleted.setOnClickListener(v -> {
            currentStatus = "completed";
            loadWatchlist();
        });
    }

    private void setupRecyclerView() {
        adapter = new WatchlistAdapter(watchlistItems, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    private void loadWatchlist() {
        if (!sharedPrefManager.isLoggedIn()) {
            showLoginPrompt();
            return;
        }

        swipeRefreshLayout.setRefreshing(true);

        ApiService apiService = ApiClient.getClient(requireContext()).create(ApiService.class);

        if (currentStatus.equals("all")) {
            Call<List<WatchlistItem>> call = apiService.getMyWatchlist();
            call.enqueue(new Callback<List<WatchlistItem>>() {
                @Override
                public void onResponse(Call<List<WatchlistItem>> call,
                                       Response<List<WatchlistItem>> response) {
                    handleWatchlistResponse(response);
                }

                @Override
                public void onFailure(Call<List<WatchlistItem>> call, Throwable t) {
                    handleWatchlistFailure(t);
                }
            });
        } else {
            Call<List<WatchlistItem>> call = apiService.getWatchlistByStatus(currentStatus);
            call.enqueue(new Callback<List<WatchlistItem>>() {
                @Override
                public void onResponse(Call<List<WatchlistItem>> call,
                                       Response<List<WatchlistItem>> response) {
                    handleWatchlistResponse(response);
                }

                @Override
                public void onFailure(Call<List<WatchlistItem>> call, Throwable t) {
                    handleWatchlistFailure(t);
                }
            });
        }
    }

    private void handleWatchlistResponse(Response<List<WatchlistItem>> response) {
        swipeRefreshLayout.setRefreshing(false);

        if (response.isSuccessful() && response.body() != null) {
            watchlistItems.clear();
            watchlistItems.addAll(response.body());
            adapter.notifyDataSetChanged();
            updateEmptyState();
        } else {
            Toast.makeText(getContext(), "Failed to load watchlist", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleWatchlistFailure(Throwable t) {
        swipeRefreshLayout.setRefreshing(false);
        Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
    }

    private void updateEmptyState() {
        if (watchlistItems.isEmpty()) {
            if (emptyState != null) emptyState.setVisibility(View.VISIBLE);
            if (recyclerView != null) recyclerView.setVisibility(View.GONE);
            if (chipGroup != null) chipGroup.setVisibility(View.GONE);
        } else {
            if (emptyState != null) emptyState.setVisibility(View.GONE);
            if (recyclerView != null) recyclerView.setVisibility(View.VISIBLE);
            if (chipGroup != null) chipGroup.setVisibility(View.VISIBLE);
        }
    }

    private void showLoginPrompt() {
        // Pastikan view sudah diinisialisasi
        if (emptyState != null) {
            emptyState.setVisibility(View.VISIBLE);
        }
        if (recyclerView != null) {
            recyclerView.setVisibility(View.GONE);
        }
        if (chipGroup != null) {
            chipGroup.setVisibility(View.GONE);
        }

        // Cari views dari rootView jika belum diinisialisasi
        if (emptyState == null && rootView != null) {
            emptyState = rootView.findViewById(R.id.emptyState);
        }
        if (btnBrowseMovies == null && rootView != null) {
            btnBrowseMovies = rootView.findViewById(R.id.btnBrowseMovies);
        }

        if (emptyState != null) {
            TextView emptyTitle = emptyState.findViewById(R.id.emptyTitle);
            TextView emptySubtitle = emptyState.findViewById(R.id.emptySubtitle);
            Button btnAction = emptyState.findViewById(R.id.btnBrowseMovies);

            if (emptyTitle != null) {
                emptyTitle.setText("Please Login");
            }
            if (emptySubtitle != null) {
                emptySubtitle.setText("Login to view your watchlist");
            }
            if (btnAction != null) {
                btnAction.setText("Go to Login");
                btnAction.setOnClickListener(v -> {
                    Intent intent = new Intent(getActivity(), LoginActivity.class);
                    startActivity(intent);
                });
            }
        }
    }

    @Override
    public void onWatchlistClick(WatchlistItem item) {
        Intent intent = new Intent(getActivity(),
                com.example.mywatchlist.activity.MovieDetailActivity.class);
        intent.putExtra("movie_id", item.getMovie().getTmdbId());
        intent.putExtra("movie_title", item.getMovie().getTitle());
        intent.putExtra("watchlist_id", item.getId());
        startActivity(intent);
    }

    @Override
    public void onWatchlistDelete(WatchlistItem item) {
        // Implementasi delete
        Toast.makeText(getContext(), "Delete feature coming soon", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onWatchlistShare(WatchlistItem item) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        String shareText = "I'm watching: " + item.getMovie().getTitle() +
                " - Status: " + item.getStatusText();
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

        Intent chooser = Intent.createChooser(shareIntent, "Share via");
        if (shareIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivity(chooser);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (sharedPrefManager != null && sharedPrefManager.isLoggedIn()) {
            loadWatchlist();
        } else if (sharedPrefManager != null && !sharedPrefManager.isLoggedIn()) {
            showLoginPrompt();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Clean up references
        rootView = null;
    }
}