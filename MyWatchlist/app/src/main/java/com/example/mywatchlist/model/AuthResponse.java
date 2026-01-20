package com.example.mywatchlist.model;

import com.google.gson.annotations.SerializedName;

public class AuthResponse {
    @SerializedName("message")
    private String message;

    @SerializedName("user")
    private User user;

    @SerializedName("token")
    private String token;

    @SerializedName("token_type")  // Optional: tambahkan jika ada di response
    private String tokenType;

    // Constructor
    public AuthResponse() {}

    // Getters
    public String getMessage() {
        return message != null ? message : "";
    }

    public User getUser() {
        return user;
    }

    public String getToken() {
        return token != null ? token : "";
    }

    public String getTokenType() {
        return tokenType != null ? tokenType : "Bearer";
    }

    // Setters (dibutuhkan oleh Retrofit/Gson)
    public void setMessage(String message) {
        this.message = message;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    // Helper method untuk cek apakah success
    public boolean isSuccess() {
        // Jika response tidak punya field 'success',
        // kita asumsikan success jika ada token
        return token != null && !token.isEmpty();
    }

    // Helper method untuk cek error
    public boolean hasError() {
        return token == null || token.isEmpty();
    }
}