package com.example.mywatchlist.api;

import com.example.mywatchlist.model.Movie;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TMDbService {

    // Base URLs
    String TMDB_BASE_URL = "https://api.themoviedb.org/3/";
    String TMDB_IMAGE_URL = "https://image.tmdb.org/t/p/w500";
    String API_KEY = "be5d634d670ae141b8350baa09c7e737"; // Dapatkan dari themoviedb.org

    // Get popular movies
    @GET("movie/popular")
    Call<TMDBResponse> getPopularMovies(
            @Query("api_key") String apiKey,
            @Query("language") String language,
            @Query("page") int page
    );

    // Search movies
    @GET("search/movie")
    Call<TMDBResponse> searchMovies(
            @Query("api_key") String apiKey,
            @Query("language") String language,
            @Query("query") String query,
            @Query("page") int page
    );

    // Get movie details
    @GET("movie/{movie_id}")
    Call<MovieDetails> getMovieDetails(
            @Path("movie_id") int movieId,
            @Query("api_key") String apiKey,
            @Query("language") String language,
            @Query("append_to_response") String appendToResponse
    );

    // Get movie credits
    @GET("movie/{movie_id}/credits")
    Call<CreditsResponse> getMovieCredits(
            @Path("movie_id") int movieId,
            @Query("api_key") String apiKey
    );

    // Response Classes
    class TMDBResponse {
        private int page;
        private List<MovieResult> results;
        private int total_pages;
        private int total_results;

        public List<MovieResult> getResults() { return results; }
        public int getPage() { return page; }
        public int getTotalPages() { return total_pages; }
    }

    class MovieResult {
        private int id;
        private String title;
        private String overview;
        private String poster_path;
        private String backdrop_path;
        private String release_date;
        private double vote_average;
        private double popularity;
        private List<Integer> genre_ids;

        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getOverview() { return overview; }
        public String getPosterPath() { return poster_path; }
        public String getBackdropPath() { return backdrop_path; }
        public String getReleaseDate() { return release_date; }
        public double getVoteAverage() { return vote_average; }
        public List<Integer> getGenreIds() { return genre_ids; }
    }

    class MovieDetails {
        private int id;
        private String title;
        private String overview;
        private String poster_path;
        private String backdrop_path;
        private String release_date;
        private int runtime;
        private double vote_average;
        private int vote_count;
        private List<Genre> genres;
        private String imdb_id;

        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getOverview() { return overview; }
        public String getPosterPath() { return poster_path; }
        public String getBackdropPath() { return backdrop_path; }
        public String getReleaseDate() { return release_date; }
        public int getRuntime() { return runtime; }
        public double getVoteAverage() { return vote_average; }
        public List<Genre> getGenres() { return genres; }
        public String getImdbId() { return imdb_id; }
    }

    class Genre {
        private int id;
        private String name;

        public int getId() { return id; }
        public String getName() { return name; }
    }

    class CreditsResponse {
        private List<Cast> cast;
        private List<Crew> crew;

        public List<Cast> getCast() { return cast; }
        public List<Crew> getCrew() { return crew; }
    }

    class Cast {
        private int id;
        private String name;
        private String character;
        private String profile_path;

        public int getId() { return id; }
        public String getName() { return name; }
        public String getCharacter() { return character; }
        public String getProfilePath() { return profile_path; }
    }

    class Crew {
        private int id;
        private String name;
        private String job;
        private String department;

        public int getId() { return id; }
        public String getName() { return name; }
        public String getJob() { return job; }
        public String getDepartment() { return department; }
    }
}