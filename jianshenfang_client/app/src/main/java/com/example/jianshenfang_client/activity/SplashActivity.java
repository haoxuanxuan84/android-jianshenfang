package com.example.jianshenfang_client.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.api.RetrofitClient;
import com.example.jianshenfang_client.utils.TokenManager;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        RetrofitClient.init(this);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            TokenManager tm = TokenManager.getInstance(this);
            if (tm.isLoggedIn()) {
                startActivity(new Intent(this, MainActivity.class));
            } else {
                startActivity(new Intent(this, LoginActivity.class));
            }
            finish();
        }, 2000);
    }
}
