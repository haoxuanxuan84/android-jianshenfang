package com.example.jianshenfang_client.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.api.RetrofitClient;
import com.example.jianshenfang_client.model.ApiResult;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReservationDetailActivity extends AppCompatActivity {

    private TextView tvCourseName, tvCoach, tvTime, tvLocation, tvStatus, tvCreateTime;
    private TextView btnCheckin, btnCancel;

    private long reservationId;
    private int status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation_detail);

        findViewById(R.id.tv_back).setOnClickListener(v -> finish());

        tvCourseName = findViewById(R.id.tv_course_name);
        tvCoach = findViewById(R.id.tv_coach);
        tvTime = findViewById(R.id.tv_time);
        tvLocation = findViewById(R.id.tv_location);
        tvStatus = findViewById(R.id.tv_status);
        tvCreateTime = findViewById(R.id.tv_create_time);
        btnCheckin = findViewById(R.id.btn_checkin);
        btnCancel = findViewById(R.id.btn_cancel);

        reservationId = getIntent().getLongExtra("reservation_id", 0);
        String courseName = getIntent().getStringExtra("course_name");
        String coachName = getIntent().getStringExtra("coach_name");
        String location = getIntent().getStringExtra("location");
        String startTime = formatTime(getIntent().getStringExtra("start_time"));
        String endTime = formatTime(getIntent().getStringExtra("end_time"));
        status = getIntent().getIntExtra("status", 0);
        String createTime = formatTime(getIntent().getStringExtra("create_time"));

        tvCourseName.setText(courseName);
        tvCoach.setText(coachName != null ? coachName : "暂无");
        tvTime.setText(startTime + " ~ " + endTime);
        tvLocation.setText(location);
        tvCreateTime.setText(createTime);

        updateStatusUi();

        btnCheckin.setOnClickListener(v -> checkinReservation());
        btnCancel.setOnClickListener(v -> cancelReservation());
    }

    private void updateStatusUi() {
        if (status == 1) {
            tvStatus.setText("已预约");
            tvStatus.setTextColor(getResources().getColor(R.color.success));
            btnCheckin.setVisibility(View.VISIBLE);
            btnCancel.setVisibility(View.VISIBLE);
        } else if (status == 2) {
            tvStatus.setText("已完成");
            tvStatus.setTextColor(getResources().getColor(R.color.primary));
            btnCheckin.setVisibility(View.GONE);
            btnCancel.setVisibility(View.GONE);
        } else {
            tvStatus.setText("已取消");
            tvStatus.setTextColor(getResources().getColor(R.color.text_secondary));
            btnCheckin.setVisibility(View.GONE);
            btnCancel.setVisibility(View.GONE);
        }
    }

    private void checkinReservation() {
        RetrofitClient.getApiService().checkinReservation(reservationId).enqueue(new Callback<ApiResult<String>>() {
            @Override
            public void onResponse(Call<ApiResult<String>> call, Response<ApiResult<String>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) {
                    status = 2;
                    updateStatusUi();
                    new AlertDialog.Builder(ReservationDetailActivity.this)
                            .setMessage("打卡完成，今天也要加油锻炼哦")
                            .setPositiveButton("确定", null)
                            .show();
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "签到失败";
                    Toast.makeText(ReservationDetailActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResult<String>> call, Throwable t) {
                Toast.makeText(ReservationDetailActivity.this, "网络错误", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cancelReservation() {
        RetrofitClient.getApiService().cancelReservation(reservationId).enqueue(new Callback<ApiResult<String>>() {
            @Override
            public void onResponse(Call<ApiResult<String>> call, Response<ApiResult<String>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) {
                    Toast.makeText(ReservationDetailActivity.this, "已取消", Toast.LENGTH_SHORT).show();
                    status = 0;
                    updateStatusUi();
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "取消失败";
                    Toast.makeText(ReservationDetailActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResult<String>> call, Throwable t) {
                Toast.makeText(ReservationDetailActivity.this, "网络错误", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String formatTime(String time) {
        if (time == null) {
            return "";
        }
        return time.replace('T', ' ');
    }
}
