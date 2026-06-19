package com.example.jianshenfang_client.api;

import android.content.Context;
import com.example.jianshenfang_client.utils.TokenManager;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

public class RetrofitClient {
    private static final String DEFAULT_BASE_URL = "http://10.13.78.143:8090/";
    private static String currentBaseUrl = DEFAULT_BASE_URL;
    private static Retrofit retrofit;
    private static ApiService apiService;
    private static TokenManager tokenManager;

    public static void init(Context context) {
        tokenManager = TokenManager.getInstance(context);
    }

    public static void setBaseUrl(String baseUrl) {
        if (!baseUrl.endsWith("/")) baseUrl += "/";
        currentBaseUrl = baseUrl;
        retrofit = null;
        apiService = null;
    }

    public static String getBaseUrl() {
        return currentBaseUrl;
    }

    public static ApiService getApiService() {
        if (apiService == null) {
            apiService = getRetrofit().create(ApiService.class);
        }
        return apiService;
    }

    private static Retrofit getRetrofit() {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            Interceptor authInterceptor = chain -> {
                okhttp3.Request original = chain.request();
                okhttp3.Request.Builder builder = original.newBuilder()
                        .header("Accept", "application/json");
                if (tokenManager != null) {
                    String token = tokenManager.getToken();
                    if (token != null && !token.isEmpty()) {
                        builder.header("Authorization", "Bearer " + token);
                    }
                }
                return chain.proceed(builder.build());
            };

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(authInterceptor)
                    .addInterceptor(logging)
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(currentBaseUrl)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}
