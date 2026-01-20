package com.example.mywatchlist.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

public class WatchlistItem implements Parcelable {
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

    // This is the method MovieDetailActivity needs.
    // It correctly returns the value from the 'movie_id' field.
    public int getTmdbId() { return movieId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Float getUserRating() { return userRating; }
    public void setUserRating(Float userRating) { this.userRating = userRating; }

    public int getRewatchCount() { return rewatchCount; }
    public void setRewatchCount(int rewatchCount) { this.rewatchCount = rewatchCount; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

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

    // Parcelable implementation
    protected WatchlistItem(Parcel in) {
        id = in.readInt();
        userId = in.readInt();
        movieId = in.readInt();
        status = in.readString();
        if (in.readByte() == 0) {
            userRating = null;
        } else {
            userRating = in.readFloat();
        }
        rewatchCount = in.readInt();
        notes = in.readString();
        createdAt = in.readString();
        updatedAt = in.readString();
        movie = in.readParcelable(Movie.class.getClassLoader());
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeInt(userId);
        dest.writeInt(movieId);
        dest.writeString(status);
        if (userRating == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeFloat(userRating);
        }
        dest.writeInt(rewatchCount);
        dest.writeString(notes);
        dest.writeString(createdAt);
        dest.writeString(updatedAt);
        dest.writeParcelable(movie, flags);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<WatchlistItem> CREATOR = new Creator<WatchlistItem>() {
        @Override
        public WatchlistItem createFromParcel(Parcel in) {
            return new WatchlistItem(in);
        }

        @Override
        public WatchlistItem[] newArray(int size) {
            return new WatchlistItem[size];
        }
    };
}