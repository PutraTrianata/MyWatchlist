package com.example.mywatchlist.fragment;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.mywatchlist.R;
import com.example.mywatchlist.activity.LoginActivity;
import com.example.mywatchlist.activity.MovieDetailActivity;
import com.example.mywatchlist.activity.PopularMoviesActivity;
import com.example.mywatchlist.adapter.WatchlistAdapter;
import com.example.mywatchlist.api.ApiClient;
import com.example.mywatchlist.api.AuthApiService;
import com.example.mywatchlist.model.WatchlistItem;
import com.example.mywatchlist.utils.SharedPrefManager;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WatchlistFragment extends Fragment implements WatchlistAdapter.OnWatchlistClickListener {

    private RecyclerView recyclerView;
    private WatchlistAdapter adapter;
    private List<WatchlistItem> watchlistItems = new ArrayList<>();
    private SwipeRefreshLayout swipeRefreshLayout;
    private View emptyState;
    private Button btnBrowseMovies;
    private ChipGroup chipGroup;
    private SharedPrefManager sharedPrefManager;

    private String currentFilter = "all";
    private boolean justReturnedFromDetail = false;

    private final ActivityResultLauncher<Intent> movieDetailLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    justReturnedFromDetail = true; // Mark that we have fresh local data.
                    Intent data = result.getData();

                    if (data.hasExtra("updated_item")) {
                        WatchlistItem returnedItem = data.getParcelableExtra("updated_item");
                        if (returnedItem != null) {
                            addOrUpdateWatchlistItem(returnedItem);
                        }
                    } else if (data.hasExtra("removed_item_id")) {
                        int removedId = data.getIntExtra("removed_item_id", -1);
                        if (removedId != -1) {
                            removeWatchlistItemById(removedId);
                        }
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_watchlist, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sharedPrefManager = SharedPrefManager.getInstance(requireContext());
        initViews(view);
        setupRecyclerView();
        setupChips();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (sharedPrefManager.isLoggedIn()) {
            loadWatchlist(); // Always try to refresh, the response handler will be smart about it.
        } else {
            showLoginPrompt();
        }
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.rvWatchlist);
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        emptyState = view.findViewById(R.id.emptyState);
        btnBrowseMovies = view.findViewById(R.id.btnBrowseMovies);
        chipGroup = view.findViewById(R.id.chipGroup);

        swipeRefreshLayout.setOnRefreshListener(this::loadWatchlist);
        btnBrowseMovies.setOnClickListener(v -> startActivity(new Intent(getActivity(), PopularMoviesActivity.class)));
    }

    private void setupChips() {
        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipAll) currentFilter = "all";
            else if (checkedId == R.id.chipPlanToWatch) currentFilter = "plan_to_watch";
            else if (checkedId == R.id.chipCompleted) currentFilter = "completed";
            loadWatchlist();
        });
    }

    private void setupRecyclerView() {
        adapter = new WatchlistAdapter(watchlistItems, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    private void loadWatchlist() {
        if (!isAdded() || !sharedPrefManager.isLoggedIn()) return;

        swipeRefreshLayout.setRefreshing(true);
        AuthApiService apiService = ApiClient.getClient(requireContext()).create(AuthApiService.class);
        Call<List<WatchlistItem>> call = currentFilter.equals("all")
                ? apiService.getMyWatchlist()
                : apiService.getWatchlistByStatus(currentFilter);

        call.enqueue(new Callback<List<WatchlistItem>>() {
            @Override
            public void onResponse(Call<List<WatchlistItem>> call, Response<List<WatchlistItem>> response) {
                // THE FIX: Check the flag here to solve the race condition.
                if (justReturnedFromDetail) {
                    justReturnedFromDetail = false; // Reset the flag and ignore this network response.
                    swipeRefreshLayout.setRefreshing(false);
                    return;
                }

                swipeRefreshLayout.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.updateList(response.body());
                    updateEmptyState();
                } else {
                    Toast.makeText(getContext(), "Failed to load watchlist", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<WatchlistItem>> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                if (isAdded()) {
                    Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void updateEmptyState() {
        boolean isEmpty = adapter.getItemCount() == 0;
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void showLoginPrompt() {
        emptyState.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        chipGroup.setVisibility(View.GONE);
        ((TextView) emptyState.findViewById(R.id.emptyTitle)).setText("Please Login");
        ((TextView) emptyState.findViewById(R.id.emptySubtitle)).setText("Login to view your watchlist");
        Button btnAction = emptyState.findViewById(R.id.btnBrowseMovies);
        btnAction.setText("Go to Login");
        btnAction.setOnClickListener(v -> startActivity(new Intent(getActivity(), LoginActivity.class)));
    }

    @Override
    public void onWatchlistClick(WatchlistItem item) {
        Intent intent = new Intent(getActivity(), MovieDetailActivity.class);
        intent.putExtra("watchlist_item", item);
        movieDetailLauncher.launch(intent);
    }

    private void addOrUpdateWatchlistItem(WatchlistItem newItem) {
        int existingPos = -1;
        for (int i = 0; i < watchlistItems.size(); i++) {
            if (watchlistItems.get(i).getId() == newItem.getId()) {
                existingPos = i;
                break;
            }
        }

        if (existingPos != -1) {
            watchlistItems.set(existingPos, newItem);
            adapter.notifyItemChanged(existingPos);
        } else {
            watchlistItems.add(0, newItem);
            adapter.notifyItemInserted(0);
            recyclerView.scrollToPosition(0);
        }
        updateEmptyState();
    }

    private void removeWatchlistItemById(int itemId) {
        int posToRemove = -1;
        for (int i = 0; i < watchlistItems.size(); i++) {
            if (watchlistItems.get(i).getId() == itemId) {
                posToRemove = i;
                break;
            }
        }

        if (posToRemove != -1) {
            watchlistItems.remove(posToRemove);
            adapter.notifyItemRemoved(posToRemove);
        }
        updateEmptyState();
    }
}
