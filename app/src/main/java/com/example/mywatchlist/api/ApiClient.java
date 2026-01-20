package com.example.mywatchlist.api;

import android.content.Context;

import com.example.mywatchlist.utils.SharedPrefManager;

import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // =================================================================================
    // PENTING: Pilih BASE_URL yang Benar untuk Situasi Anda
    // =================================================================================
    //
    // OPSI 1: Jika Anda menjalankan aplikasi di EMULATOR ANDROID.
    // Alamat IP 10.0.2.2 adalah alias khusus untuk localhost dari emulator.
    // private static final String BASE_URL = "http://10.0.2.2:8000/api/";
    //
    // OPSI 2: Jika Anda menjalankan aplikasi di PERANGKAT FISIK (HP).
    // Pastikan HP dan komputer (server) terhubung ke jaringan Wi-Fi yang sama.
    // Ganti dengan alamat IP lokal dari komputer yang menjalankan server Laravel.
    private static final String BASE_URL = "http://172.14.1.78:8000/api/";


    private static Retrofit retrofit = null;

    public static Retrofit getClient(Context context) {
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        Interceptor authInterceptor = chain -> {
            Request original = chain.request();
            Request.Builder builder = original.newBuilder();

            SharedPrefManager sharedPrefManager = SharedPrefManager.getInstance(context);
            String token = sharedPrefManager.getToken();
            if (token != null) {
                builder.addHeader("Authorization", "Bearer " + token);
            }

            Request request = builder.build();
            return chain.proceed(request);
        };

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(loggingInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS) // Menambah waktu tunggu koneksi
                .readTimeout(30, TimeUnit.SECONDS)    // Menambah waktu tunggu membaca data
                .writeTimeout(30, TimeUnit.SECONDS)   // Menambah waktu tunggu menulis data
                .build();

        retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        return retrofit;
    }
}
