package com.example.mywatchlist.api;

import com.example.mywatchlist.model.AuthResponse;
import com.example.mywatchlist.model.Movie;
import com.example.mywatchlist.model.WatchlistItem;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // ===== AUTHENTICATION =====
    @POST("register")
    Call<AuthResponse> registerUser(
            @Body RegisterRequest request
    );

    @POST("login")
    Call<AuthResponse> loginUser(
            @Body LoginRequest request
    );

    @POST("logout")
    Call<Void> logoutUser();

    // ===== MOVIES =====
    @GET("movies/popular")
    Call<MovieResponse> getPopularMovies();

    @GET("movies/search")
    Call<MovieResponse> searchMovies(
            @Query("query") String query
    );

    @GET("movies/{tmdbId}")
    Call<Movie> getMovieDetails(
            @Path("tmdbId") int tmdbId
    );

    // ===== WATCHLIST CRUD =====
    @POST("watchlist/add")
    Call<WatchlistItem> addToWatchlist(
            @Body WatchlistRequest request
    );

    @GET("watchlist/my")
    Call<List<WatchlistItem>> getMyWatchlist();

    @GET("watchlist/status/{status}")
    Call<List<WatchlistItem>> getWatchlistByStatus(
            @Path("status") String status
    );

    @PUT("watchlist/update/{id}")
    Call<WatchlistItem> updateWatchlist(
            @Path("id") int id,
            @Body UpdateWatchlistRequest request
    );

    @DELETE("watchlist/remove/{id}")
    Call<Void> removeFromWatchlist(
            @Path("id") int id
    );

    @GET("watchlist/stats")
    Call<StatsResponse> getWatchlistStats();

    // ===== REQUEST CLASSES =====
    class RegisterRequest {
        public String name;
        public String email;
        public String password;
        public String password_confirmation;

        public RegisterRequest() {} // Default constructor for Gson

        public RegisterRequest(String name, String email, String password, String confirmPassword) {
            this.name = name;
            this.email = email;
            this.password = password;
            this.password_confirmation = confirmPassword;
        }

        // Getters and Setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }

        public String getPasswordConfirmation() { return password_confirmation; }
        public void setPasswordConfirmation(String passwordConfirmation) {
            this.password_confirmation = passwordConfirmation;
        }
    }

    class LoginRequest {
        public String email;
        public String password;

        public LoginRequest() {} // Default constructor for Gson

        public LoginRequest(String email, String password) {
            this.email = email;
            this.password = password;
        }

        // Getters and Setters
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    class WatchlistRequest {
        public int tmdb_id;
        public String title;
        public String status;
        public Float user_rating;
        public String notes;

        public WatchlistRequest() {} // Default constructor for Gson

        public WatchlistRequest(int tmdbId, String title, String status, Float userRating, String notes) {
            this.tmdb_id = tmdbId;
            this.title = title;
            this.status = status;
            this.user_rating = userRating;
            this.notes = notes;
        }

        // Getters and Setters
        public int getTmdbId() { return tmdb_id; }
        public void setTmdbId(int tmdbId) { this.tmdb_id = tmdbId; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public Float getUserRating() { return user_rating; }
        public void setUserRating(Float userRating) { this.user_rating = userRating; }

        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    class UpdateWatchlistRequest {
        public String status;
        public Float user_rating;
        public String notes;
        public boolean rewatch_count;

        public UpdateWatchlistRequest() {} // Default constructor for Gson

        public UpdateWatchlistRequest(String status, Float userRating, String notes, boolean incrementRewatch) {
            this.status = status;
            this.user_rating = userRating;
            this.notes = notes;
            this.rewatch_count = incrementRewatch;
        }

        // Getters and Setters
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public Float getUserRating() { return user_rating; }
        public void setUserRating(Float userRating) { this.user_rating = userRating; }

        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }

        public boolean isRewatchCount() { return rewatch_count; }
        public void setRewatchCount(boolean rewatchCount) { this.rewatch_count = rewatchCount; }
    }

    // ===== RESPONSE CLASSES =====
    class MovieResponse {
        public List<Movie> movies;

        public MovieResponse() {} // Default constructor for Gson

        public List<Movie> getMovies() {
            return movies;
        }

        public void setMovies(List<Movie> movies) {
            this.movies = movies;
        }
    }

    class WatchlistResponse {
        public int count;
        public List<WatchlistItem> watchlists;

        public WatchlistResponse() {} // Default constructor for Gson

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public List<WatchlistItem> getWatchlists() {
            return watchlists;
        }

        public void setWatchlists(List<WatchlistItem> watchlists) {
            this.watchlists = watchlists;
        }
    }

    class StatsResponse {
        public int total_movies;
        public int completed;
        public float avg_rating; // Tambahkan field lain jika ada

        public StatsResponse() {} // Default constructor for Gson

        public int getTotalMovies() {
            return total_movies;
        }

        public void setTotalMovies(int totalMovies) {
            this.total_movies = totalMovies;
        }

        public int getCompleted() {
            return completed;
        }

        public void setCompleted(int completed) {
            this.completed = completed;
        }

        public float getAvgRating() {
            return avg_rating;
        }

        public void setAvgRating(float avgRating) {
            this.avg_rating = avgRating;
        }
    }
}