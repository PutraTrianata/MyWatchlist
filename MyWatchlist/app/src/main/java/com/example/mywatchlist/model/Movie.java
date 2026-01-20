package com.example.mywatchlist.model;

import com.google.gson.annotations.SerializedName;

public class Movie {
    @SerializedName("id")
    private int id;

    @SerializedName("tmdb_id")
    private int tmdbId;

    @SerializedName("title")
    private String title;

    @SerializedName("overview")
    private String overview;

    @SerializedName("poster_path")
    private String posterPath;

    @SerializedName("backdrop_path")
    private String backdropPath;

    @SerializedName("release_date")
    private String releaseDate;

    @SerializedName("vote_average")
    private double voteAverage;

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTmdbId() { return tmdbId; }
    public void setTmdbId(int tmdbId) { this.tmdbId = tmdbId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getOverview() { return overview; }
    public void setOverview(String overview) { this.overview = overview; }

    public String getPosterPath() {
        if (posterPath != null && !posterPath.startsWith("http")) {
            return "https://image.tmdb.org/t/p/w500" + posterPath;
        }
        return posterPath;
    }
    public void setPosterPath(String posterPath) { this.posterPath = posterPath; }

    // TAMBAHKAN GETTER & SETTER UNTUK backdropPath
    public String getBackdropPath() {
        if (backdropPath != null && !backdropPath.startsWith("http")) {
            return "https://image.tmdb.org/t/p/w500" + backdropPath;
        }
        return backdropPath;
    }

    public void setBackdropPath(String backdropPath) {
        this.backdropPath = backdropPath;
    }

    public String getReleaseDate() { return releaseDate; }
    public void setReleaseDate(String releaseDate) { this.releaseDate = releaseDate; }

    public double getVoteAverage() { return voteAverage; }
    public void setVoteAverage(double voteAverage) { this.voteAverage = voteAverage; }

    // Hapus method getFullPosterPath() karena redundant dengan getPosterPath()
    // private String getFullPosterPath() {
    //     return "https://image.tmdb.org/t/p/w500" + posterPath;
    // }
}