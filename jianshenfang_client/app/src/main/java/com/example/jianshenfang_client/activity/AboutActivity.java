package com.example.jianshenfang_client.activity;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.jianshenfang_client.R;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        findViewById(R.id.tv_back).setOnClickListener(v -> finish());
    }
}
