package com.example.mywatchlist.model;

import com.google.gson.annotations.SerializedName;

public class WatchlistItem {
    @SerializedName("id")
    private int id;

    @SerializedName("user_id")
    private int userId;

    @SerializedName("movie_id")
    private int movieId;

    @SerializedName("status")
    private String status; // plan_to_watch, watching, completed, dropped

    @SerializedName("user_rating")
    private Float userRating;

    @SerializedName("rewatch_count")
    private int rewatchCount;

    @SerializedName("notes")
    private String notes;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    @SerializedName("movie")
    private Movie movie;

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getMovieId() { return movieId; }
    public void setMovieId(int movieId) { this.movieId = movieId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Float getUserRating() { return userRating; }
    public void setUserRating(Float userRating) { this.userRating = userRating; }

    public int getRewatchCount() { return rewatchCount; }
    public void setRewatchCount(int rewatchCount) { this.rewatchCount = rewatchCount; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    // TAMBAHKAN GETTER & SETTER UNTUK createdAt
    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // TAMBAHKAN GETTER & SETTER UNTUK updatedAt
    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Movie getMovie() { return movie; }
    public void setMovie(Movie movie) { this.movie = movie; }

    // Helper method to get status text
    public String getStatusText() {
        if (status == null) return "Unknown";

        switch (status) {
            case "plan_to_watch": return "Plan to Watch";
            case "watching": return "Watching";
            case "completed": return "Completed";
            case "dropped": return "Dropped";
            default: return status;
        }
    }

    // Helper method untuk format tanggal
    public String getFormattedDate() {
        if (createdAt == null || createdAt.isEmpty()) {
            return "";
        }
        try {
            // Format: "2024-01-15T10:30:00.000000Z" → "Jan 15"
            String[] parts = createdAt.split("T")[0].split("-");
            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int day = Integer.parseInt(parts[2]);

            String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

            return monthNames[month - 1] + " " + day;
        } catch (Exception e) {
            return createdAt;
        }
    }


}