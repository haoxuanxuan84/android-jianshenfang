package com.example.jianshenfang_client.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.adapter.ReservationAdapter;
import com.example.jianshenfang_client.api.RetrofitClient;
import com.example.jianshenfang_client.model.ApiResult;
import com.example.jianshenfang_client.model.ReservationVO;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;

public class MyReservationsActivity extends AppCompatActivity {

    private TextView tabAll, tabBooked, tabCompleted, tabCancelled;
    private RecyclerView rvReservations;
    private ReservationAdapter adapter;
    private int currentStatus = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reservations);

        findViewById(R.id.tv_back).setOnClickListener(v -> finish());

        tabAll = findViewById(R.id.tab_all);
        tabBooked = findViewById(R.id.tab_booked);
        tabCompleted = findViewById(R.id.tab_completed);
        tabCancelled = findViewById(R.id.tab_cancelled);
        rvReservations = findViewById(R.id.rv_reservations);

        rvReservations.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReservationAdapter(this);
        rvReservations.setAdapter(adapter);

        adapter.setOnItemClickListener(vo -> {
            Intent intent = new Intent(this, ReservationDetailActivity.class);
            intent.putExtra("reservation_id", vo.getId());
            intent.putExtra("schedule_id", vo.getScheduleId());
            intent.putExtra("course_name", vo.getCourseName());
            intent.putExtra("coach_name", vo.getCoachName());
            intent.putExtra("location", vo.getLocation());
            intent.putExtra("start_time", vo.getStartTime());
            intent.putExtra("end_time", vo.getEndTime());
            intent.putExtra("status", vo.getStatus());
            intent.putExtra("create_time", vo.getCreateTime());
            startActivity(intent);
        });

        tabAll.setOnClickListener(v -> { currentStatus = 0; updateTabs(); loadData(); });
        tabBooked.setOnClickListener(v -> { currentStatus = 1; updateTabs(); loadData(); });
        tabCompleted.setOnClickListener(v -> { currentStatus = 2; updateTabs(); loadData(); });
        tabCancelled.setOnClickListener(v -> { currentStatus = 3; updateTabs(); loadData(); });

        loadData();
    }

    private void updateTabs() {
        tabAll.setTextColor(currentStatus == 0 ? getResources().getColor(R.color.primary) : getResources().getColor(R.color.text_secondary));
        tabBooked.setTextColor(currentStatus == 1 ? getResources().getColor(R.color.primary) : getResources().getColor(R.color.text_secondary));
        tabCompleted.setTextColor(currentStatus == 2 ? getResources().getColor(R.color.primary) : getResources().getColor(R.color.text_secondary));
        tabCancelled.setTextColor(currentStatus == 3 ? getResources().getColor(R.color.primary) : getResources().getColor(R.color.text_secondary));
    }

    private void loadData() {
        RetrofitClient.getApiService().getMyReservations(currentStatus).enqueue(new Callback<ApiResult<List<ReservationVO>>>() {
            @Override
            public void onResponse(Call<ApiResult<List<ReservationVO>>> call, Response<ApiResult<List<ReservationVO>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) {
                    adapter.setData(response.body().getData());
                }
            }
            @Override
            public void onFailure(Call<ApiResult<List<ReservationVO>>> call, Throwable t) {}
        });
    }
}
