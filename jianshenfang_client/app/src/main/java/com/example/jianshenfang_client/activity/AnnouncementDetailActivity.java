package com.example.jianshenfang_client.activity;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.api.RetrofitClient;
import com.example.jianshenfang_client.model.Announcement;
import com.example.jianshenfang_client.model.ApiResult;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnnouncementDetailActivity extends AppCompatActivity {

    private TextView tvTitle, tvTime, tvContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_announcement_detail);

        findViewById(R.id.tv_back).setOnClickListener(v -> finish());

        tvTitle = findViewById(R.id.tv_title);
        tvTime = findViewById(R.id.tv_time);
        tvContent = findViewById(R.id.tv_content);

        long id = getIntent().getLongExtra("announcement_id", 0);
        loadDetail(id);
    }

    private void loadDetail(long id) {
        RetrofitClient.getApiService().getAnnouncementDetail(id).enqueue(new Callback<ApiResult<Announcement>>() {
            @Override
            public void onResponse(Call<ApiResult<Announcement>> call, Response<ApiResult<Announcement>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) {
                    Announcement a = response.body().getData();
                    tvTitle.setText(a.getTitle());
                    tvTime.setText(a.getCreateTime());
                    tvContent.setText(a.getContent());
                }
            }
            @Override
            public void onFailure(Call<ApiResult<Announcement>> call, Throwable t) {}
        });
    }
}
