package com.example.mywatchlist.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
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

    static class WatchlistViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPoster;
        TextView tvTitle, tvStatus, tvMyRating, tvNotes, tvAddedDate;

        public WatchlistViewHolder(@NonNull View itemView) {
            super(itemView);

            ivPoster = itemView.findViewById(R.id.ivPoster);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvMyRating = itemView.findViewById(R.id.tvMyRating);
            tvNotes = itemView.findViewById(R.id.tvNotes);
            tvAddedDate = itemView.findViewById(R.id.tvAddedDate);
        }

        public void bind(WatchlistItem item) {
            if (item.getMovie() == null) {
                tvTitle.setText("Data not available");
                tvStatus.setVisibility(View.GONE);
                tvMyRating.setVisibility(View.GONE);
                tvNotes.setVisibility(View.GONE);
                tvAddedDate.setVisibility(View.GONE);
                ivPoster.setImageResource(R.drawable.placeholder_poster);
                return;
            }

            tvTitle.setText(item.getMovie().getTitle());

            tvStatus.setText(item.getStatusText());
            setStatusColor(item.getStatus());
            tvStatus.setVisibility(View.VISIBLE);

            if (item.getUserRating() != null && item.getUserRating() > 0) {
                tvMyRating.setText(String.format("%.1f", item.getUserRating()));
                tvMyRating.setVisibility(View.VISIBLE);
            } else {
                tvMyRating.setVisibility(View.GONE);
            }

            if (item.getNotes() != null && !item.getNotes().isEmpty()) {
                tvNotes.setText(item.getNotes());
                tvNotes.setVisibility(View.VISIBLE);
            } else {
                tvNotes.setVisibility(View.GONE);
            }

            if (item.getCreatedAt() != null) {
                tvAddedDate.setText(formatDate(item.getCreatedAt()));
                tvAddedDate.setVisibility(View.VISIBLE);
            } else {
                 tvAddedDate.setVisibility(View.GONE);
            }

            // THE FIX: Properly handle recycled views and missing posters.
            if (item.getMovie().getPosterPath() != null && !item.getMovie().getPosterPath().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(item.getMovie().getPosterPath())
                        .placeholder(R.drawable.placeholder_poster)
                        .error(R.drawable.placeholder_poster) 
                        .into(ivPoster);
            } else {
                ivPoster.setImageResource(R.drawable.placeholder_poster);
            }
        }

        private void setStatusColor(String status) {
            int colorRes;
            if (status == null) status = "";
            switch (status) {
                case "plan_to_watch": colorRes = R.color.status_plan; break;
                case "watching": colorRes = R.color.status_watching; break;
                case "completed": colorRes = R.color.status_completed; break;
                case "dropped": colorRes = R.color.status_dropped; break;
                default: colorRes = R.color.gray_500;
            }
            tvStatus.setBackgroundColor(itemView.getContext().getColor(colorRes));
        }

        private String formatDate(String dateString) {
            if (dateString == null) return "";
            try {
                String[] parts = dateString.split("T")[0].split("-");
                int year = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]);
                int day = Integer.parseInt(parts[2]);
                String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
                return monthNames[month - 1] + " " + day + ", " + year;
            } catch (Exception e) {
                return dateString;
            }
        }
    }
}
