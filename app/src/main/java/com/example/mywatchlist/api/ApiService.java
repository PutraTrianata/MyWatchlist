package com.example.mywatchlist.api;

import com.example.mywatchlist.model.AuthResponse;
import com.example.mywatchlist.model.Movie;
import com.example.mywatchlist.model.MovieResponse;
import com.example.mywatchlist.model.User;
import com.example.mywatchlist.model.WatchlistItem;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // AUTH
    @POST("register")
    Call<AuthResponse> registerUser(@Body RegisterRequest request);

    @POST("login")
    Call<AuthResponse> loginUser(@Body LoginRequest request);

    @POST("logout")
    Call<Void> logoutUser();

    @PUT("profile/update")
    Call<AuthResponse> updateProfile(@Body ProfileUpdateRequest request);

    // MOVIES
    @GET("movies/popular")
    Call<MovieResponse> getPopularMovies();

    @GET("movies/search")
    Call<MovieResponse> searchMovies(@Query("query") String query);

    @GET("movies/{tmdbId}")
    Call<Movie> getMovieDetails(@Path("tmdbId") int tmdbId);

    // WATCHLIST
    @POST("watchlist/add")
    Call<WatchlistItem> addToWatchlist(@Body WatchlistRequest request);

    @GET("watchlist/my")
    Call<List<WatchlistItem>> getMyWatchlist();

    @GET("watchlist/item/{tmdbId}")
    Call<WatchlistItem> getWatchlistItemByTmdbId(@Path("tmdbId") int tmdbId);

    @GET("watchlist/status/{status}")
    Call<List<WatchlistItem>> getWatchlistByStatus(@Path("status") String status);

    @PUT("watchlist/update/{id}")
    Call<WatchlistItem> updateWatchlist(@Path("id") int id, @Body UpdateWatchlistRequest request);

    @DELETE("watchlist/remove/{id}")
    Call<Void> removeFromWatchlist(@Path("id") int id);

    @GET("watchlist/stats")
    Call<StatsResponse> getWatchlistStats();

    // REQUESTS
    class ProfileUpdateRequest {
        public String name;
        public String email;

        public ProfileUpdateRequest(String name, String email) {
            this.name = name;
            this.email = email;
        }
    }

    class WatchlistRequest {
        @SerializedName("tmdb_id")
        public int tmdbId;
        @SerializedName("title")
        public String title;
        @SerializedName("status")
        public String status;
        @SerializedName("user_rating")
        public Float userRating;
        @SerializedName("notes")
        public String notes;

        public WatchlistRequest(int tmdbId, String title, String status, Float userRating, String notes) {
            this.tmdbId = tmdbId;
            this.title = title;
            this.status = status;
            this.userRating = userRating;
            this.notes = notes;
        }
    }

    class UpdateWatchlistRequest {
        @SerializedName("status")
        public String status;
        @SerializedName("user_rating")
        public Float userRating;
        @SerializedName("notes")
        public String notes;
        @SerializedName("rewatch_count")
        public boolean incrementRewatch;

        public UpdateWatchlistRequest(String status, Float userRating, String notes, boolean incrementRewatch) {
            this.status = status;
            this.userRating = userRating;
            this.notes = notes;
            this.incrementRewatch = incrementRewatch;
        }
    }

    class RegisterRequest {
        @SerializedName("name")
        public String name;
        @SerializedName("email")
        public String email;
        @SerializedName("password")
        public String password;
        @SerializedName("password_confirmation")
        public String passwordConfirmation;
        public RegisterRequest(String name, String email, String password, String confirm) {
            this.name = name;
            this.email = email;
            this.password = password;
            this.passwordConfirmation = confirm;
        }
    }

    class LoginRequest {
        public String email, password;
        public LoginRequest(String email, String password) { this.email = email; this.password = password; }
    }

    class StatsResponse {
        public int total_movies, completed;
        public float avg_rating;

        public int getTotalMovies() {
            return total_movies;
        }

        public void setTotalMovies(int total_movies) {
            this.total_movies = total_movies;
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

        public void setAvgRating(float avg_rating) {
            this.avg_rating = avg_rating;
        }
    }
}
