package com.example.mywatchlist.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mywatchlist.R;
import com.example.mywatchlist.model.WatchlistItem;

import java.util.List;

public class WatchlistAdapter extends RecyclerView.Adapter<WatchlistAdapter.WatchlistViewHolder> {

    private List<WatchlistItem> watchlistItems;
    private OnWatchlistClickListener listener;

    public interface OnWatchlistClickListener {
        void onWatchlistClick(WatchlistItem item);
        void onWatchlistDelete(WatchlistItem item);
        void onWatchlistShare(WatchlistItem item);
    }

    public WatchlistAdapter(List<WatchlistItem> watchlistItems, OnWatchlistClickListener listener) {
        this.watchlistItems = watchlistItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public WatchlistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_watchlist, parent, false);
        return new WatchlistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WatchlistViewHolder holder, int position) {
        WatchlistItem item = watchlistItems.get(position);
        holder.bind(item);

        // Item click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onWatchlistClick(item);
            }
        });

        // Menu button click
        holder.btnMenu.setOnClickListener(v -> showPopupMenu(v, item));
    }

    @Override
    public int getItemCount() {
        return watchlistItems.size();
    }

    public void updateList(List<WatchlistItem> newList) {
        watchlistItems.clear();
        watchlistItems.addAll(newList);
        notifyDataSetChanged();
    }

    public void removeItem(int position) {
        watchlistItems.remove(position);
        notifyItemRemoved(position);
    }

    public WatchlistItem getItem(int position) {
        return watchlistItems.get(position);
    }

    private void showPopupMenu(View view, WatchlistItem item) {
        PopupMenu popupMenu = new PopupMenu(view.getContext(), view);
        popupMenu.inflate(R.menu.watchlist_item_menu);

        popupMenu.setOnMenuItemClickListener(menuItem -> {
            int id = menuItem.getItemId();

            if (id == R.id.menu_delete && listener != null) {
                listener.onWatchlistDelete(item);
                return true;
            }

            if (id == R.id.menu_share && listener != null) {
                listener.onWatchlistShare(item);
                return true;
            }

            if (id == R.id.menu_mark_completed) {
                // Implement marking as completed
                Toast.makeText(view.getContext(),
                        "Marked as completed", Toast.LENGTH_SHORT).show();
                return true;
            }

            return false;
        });

        popupMenu.show();
    }

    static class WatchlistViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPoster, btnMenu;
        TextView tvTitle, tvStatus, tvMyRating, tvNotes, tvAddedDate;

        public WatchlistViewHolder(@NonNull View itemView) {
            super(itemView);

            ivPoster = itemView.findViewById(R.id.ivPoster);
            btnMenu = itemView.findViewById(R.id.btnMenu);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvMyRating = itemView.findViewById(R.id.tvMyRating);
            tvNotes = itemView.findViewById(R.id.tvNotes);
            tvAddedDate = itemView.findViewById(R.id.tvAddedDate);
        }

        public void bind(WatchlistItem item) {
            // Title
            tvTitle.setText(item.getMovie().getTitle());

            // Status with color coding
            tvStatus.setText(item.getStatusText());
            setStatusColor(item.getStatus());

            // Rating
            if (item.getUserRating() != null && item.getUserRating() > 0) {
                tvMyRating.setText(String.format("%.1f", item.getUserRating()));
                tvMyRating.setVisibility(View.VISIBLE);
            } else {
                tvMyRating.setVisibility(View.GONE);
            }

            // Notes
            if (item.getNotes() != null && !item.getNotes().isEmpty()) {
                tvNotes.setText(item.getNotes());
                tvNotes.setVisibility(View.VISIBLE);
            } else {
                tvNotes.setVisibility(View.GONE);
            }

            // Added date
            if (item.getCreatedAt() != null) {
                tvAddedDate.setText(formatDate(item.getCreatedAt()));
            }

            // Poster image
            if (item.getMovie().getPosterPath() != null) {
                Glide.with(itemView.getContext())
                        .load(item.getMovie().getPosterPath())
                        .placeholder(R.drawable.placeholder_poster)
                        .into(ivPoster);
            }
        }

        private void setStatusColor(String status) {
            int colorRes;
            switch (status) {
                case "plan_to_watch":
                    colorRes = R.color.status_plan;
                    break;
                case "watching":
                    colorRes = R.color.status_watching;
                    break;
                case "completed":
                    colorRes = R.color.status_completed;
                    break;
                case "dropped":
                    colorRes = R.color.status_dropped;
                    break;
                default:
                    colorRes = R.color.gray_500;
            }
            tvStatus.setBackgroundColor(itemView.getContext().getColor(colorRes));
        }

        private String formatDate(String dateString) {
            // Simple date formatting
            try {
                // Format: "2024-01-15T10:30:00.000000Z" → "Jan 15, 2024"
                String[] parts = dateString.split("T")[0].split("-");
                int year = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]);
                int day = Integer.parseInt(parts[2]);

                String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

                return monthNames[month - 1] + " " + day + ", " + year;
            } catch (Exception e) {
                return dateString;
            }
        }
    }
}