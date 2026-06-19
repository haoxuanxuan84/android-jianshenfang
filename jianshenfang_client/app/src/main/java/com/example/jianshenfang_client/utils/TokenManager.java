package com.example.jianshenfang_client.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class TokenManager {
    private static final String PREFS_NAME = "gym_prefs";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_AVATAR = "avatar";
    private static final String KEY_SERVER_URL = "server_url";

    private static TokenManager instance;
    private final SharedPreferences prefs;

    private TokenManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static TokenManager getInstance(Context context) {
        if (instance == null) {
            instance = new TokenManager(context.getApplicationContext());
        }
        return instance;
    }

    public void saveLoginInfo(String token, Long userId, String username, String avatar) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_USERNAME, username)
                .putString(KEY_AVATAR, avatar)
                .apply();
    }

    public String getToken() { return prefs.getString(KEY_TOKEN, null); }
    public Long getUserId() { return prefs.getLong(KEY_USER_ID, -1); }
    public String getUsername() { return prefs.getString(KEY_USERNAME, ""); }
    public String getAvatar() { return prefs.getString(KEY_AVATAR, null); }

    public boolean isLoggedIn() {
        String token = getToken();
        return token != null && !token.isEmpty();
    }

    public void setServerUrl(String url) { prefs.edit().putString(KEY_SERVER_URL, url).apply(); }
    public String getServerUrl() { return prefs.getString(KEY_SERVER_URL, null); }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
