package com.example.mywatchlist.api;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.mywatchlist.utils.SharedPrefManager;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String BASE_URL = "http://192.168.1.5:8000/api/"; // Ganti dengan IP Laravel Anda

    private static Retrofit retrofit = null;
    private static SharedPrefManager sharedPrefManager;

    public static Retrofit getClient(Context context) {
        if (sharedPrefManager == null) {
            sharedPrefManager = SharedPrefManager.getInstance(context);
        }

        if (retrofit == null) {
            OkHttpClient.Builder httpClient = new OkHttpClient.Builder();

            // Add interceptor untuk menambahkan token ke header
            httpClient.addInterceptor(chain -> {
                Request original = chain.request();
                Request.Builder requestBuilder = original.newBuilder();

                // Tambahkan token jika ada
                String token = sharedPrefManager.getToken();
                if (token != null && !token.isEmpty()) {
                    requestBuilder.addHeader("Authorization", "Bearer " + token);
                }

                requestBuilder.addHeader("Accept", "application/json");
                requestBuilder.addHeader("Content-Type", "application/json");

                Request request = requestBuilder.build();
                return chain.proceed(request);
            });

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(httpClient.build())
                    .build();
        }
        return retrofit;
    }
}