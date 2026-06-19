package com.example.jianshenfang_client.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.api.RetrofitClient;
import com.example.jianshenfang_client.config.CourseImageConfig;
import com.example.jianshenfang_client.model.ApiResult;
import com.example.jianshenfang_client.model.Course;
import com.example.jianshenfang_client.model.ReservationVO;
import com.example.jianshenfang_client.model.ScheduleVO;
import com.example.jianshenfang_client.utils.ImageLoader;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.ArrayList;
import java.util.List;

public class CourseDetailActivity extends AppCompatActivity {

    private TextView tvBack, tvTitle, tvCourseName, tvDuration, tvDifficulty, tvCalorie, tvDescription, btnReserve;
    private ImageView ivCover;
    private LinearLayout llSchedules;

    private long courseId;
    private long selectedScheduleId = -1;
    private final List<ScheduleVO> schedules = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_detail);

        courseId = getIntent().getLongExtra("course_id", 0);

        tvBack = findViewById(R.id.tv_back);
        tvTitle = findViewById(R.id.tv_title);
        tvCourseName = findViewById(R.id.tv_course_name);
        tvDuration = findViewById(R.id.tv_duration);
        tvDifficulty = findViewById(R.id.tv_difficulty);
        tvCalorie = findViewById(R.id.tv_calorie);
        tvDescription = findViewById(R.id.tv_description);
        ivCover = findViewById(R.id.iv_cover);
        llSchedules = findViewById(R.id.ll_schedules);
        btnReserve = findViewById(R.id.btn_reserve);

        tvBack.setOnClickListener(v -> finish());
        btnReserve.setOnClickListener(v -> {
            if (selectedScheduleId <= 0) {
                Toast.makeText(this, "请先选择一个排课时间", Toast.LENGTH_SHORT).show();
                return;
            }
            doReserve(selectedScheduleId);
        });

        loadCourseDetail();
        loadSchedules();
    }

    private void loadCourseDetail() {
        RetrofitClient.getApiService().getCourseDetail(courseId).enqueue(new Callback<ApiResult<Course>>() {
            @Override
            public void onResponse(Call<ApiResult<Course>> call, Response<ApiResult<Course>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) {
                    Course c = response.body().getData();
                    tvTitle.setText(c.getName());
                    tvCourseName.setText(c.getName());
                    tvDuration.setText(c.getDuration() + "分钟");
                    String diff = c.getDifficulty() == 1 ? "初级" : c.getDifficulty() == 2 ? "中级" : "高级";
                    tvDifficulty.setText(diff);
                    tvCalorie.setText(c.getCalorie() + "千卡");
                    tvDescription.setText(c.getDescription());
                    ImageLoader.load(CourseDetailActivity.this,
                            CourseImageConfig.resolveCoverImage(c.getId(), c.getCoverImage()),
                            ivCover);
                }
            }

            @Override
            public void onFailure(Call<ApiResult<Course>> call, Throwable t) {}
        });
    }

    private void loadSchedules() {
        RetrofitClient.getApiService().getScheduleList(null).enqueue(new Callback<ApiResult<List<ScheduleVO>>>() {
            @Override
            public void onResponse(Call<ApiResult<List<ScheduleVO>>> call, Response<ApiResult<List<ScheduleVO>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) {
                    schedules.clear();
                    for (ScheduleVO s : response.body().getData()) {
                        if (s.getCourseId() != null && s.getCourseId().equals(courseId)) {
                            schedules.add(s);
                        }
                    }
                    renderSchedules();
                }
            }

            @Override
            public void onFailure(Call<ApiResult<List<ScheduleVO>>> call, Throwable t) {}
        });
    }

    private void renderSchedules() {
        llSchedules.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        if (schedules.isEmpty()) {
            TextView emptyView = new TextView(this);
            emptyView.setText("暂无排课");
            emptyView.setTextColor(getResources().getColor(R.color.text_secondary));
            emptyView.setTextSize(14);
            emptyView.setPadding(16, 8, 16, 8);
            llSchedules.addView(emptyView);
            return;
        }

        for (ScheduleVO schedule : schedules) {
            View itemView = inflater.inflate(R.layout.item_schedule, llSchedules, false);
            View contentLayout = itemView.findViewById(R.id.layout_schedule_content);
            TextView tvCoach = itemView.findViewById(R.id.tv_coach_name);
            TextView tvTime = itemView.findViewById(R.id.tv_time);
            TextView tvLocation = itemView.findViewById(R.id.tv_location);
            TextView tvCapacity = itemView.findViewById(R.id.tv_capacity);
            TextView tvStatus = itemView.findViewById(R.id.tv_status);

            tvCoach.setText(schedule.getCoachName());
            tvTime.setText(formatTime(schedule.getStartTime()) + " ~ " + formatTime(schedule.getEndTime()));
            tvLocation.setText(schedule.getLocation());
            tvCapacity.setText(schedule.getCurrentCount() + "/" + schedule.getMaxCapacity());

            boolean full = schedule.getCurrentCount() >= schedule.getMaxCapacity();
            if (full) {
                tvStatus.setText("已满");
                tvStatus.setTextColor(getResources().getColor(R.color.danger));
            } else {
                tvStatus.setText("可预约");
                tvStatus.setTextColor(getResources().getColor(R.color.success));
            }

            boolean selected = schedule.getId() == selectedScheduleId;
            CardView cardView = (CardView) itemView;
            cardView.setCardElevation(selected ? 6f : 1f);
            contentLayout.setBackgroundResource(selected
                    ? R.drawable.schedule_item_selected
                    : R.drawable.schedule_item_normal);
            if (selected) {
                tvCoach.setTextColor(getResources().getColor(R.color.primary));
                tvStatus.setText("已选择");
                tvStatus.setTextColor(getResources().getColor(R.color.primary));
            }

            itemView.setOnClickListener(v -> {
                if (full) {
                    Toast.makeText(this, "该时段已满", Toast.LENGTH_SHORT).show();
                    return;
                }
                selectedScheduleId = schedule.getId();
                renderSchedules();
            });

            llSchedules.addView(itemView);
        }
    }

    private String formatTime(String time) {
        if (time == null) {
            return "";
        }
        return time.replace('T', ' ');
    }

    private void doReserve(long scheduleId) {
        Toast.makeText(this, "预约中...", Toast.LENGTH_SHORT).show();
        RetrofitClient.getApiService().createReservation(scheduleId).enqueue(new Callback<ApiResult<ReservationVO>>() {
            @Override
            public void onResponse(Call<ApiResult<ReservationVO>> call, Response<ApiResult<ReservationVO>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) {
                    Toast.makeText(CourseDetailActivity.this, "预约成功!", Toast.LENGTH_SHORT).show();
                    openReservationDetail(response.body().getData());
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "预约失败";
                    Toast.makeText(CourseDetailActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResult<ReservationVO>> call, Throwable t) {
                Toast.makeText(CourseDetailActivity.this, "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openReservationDetail(ReservationVO vo) {
        if (vo == null) {
            return;
        }
        Intent intent = new Intent(this, ReservationDetailActivity.class);
        intent.putExtra("reservation_id", vo.getId());
        intent.putExtra("schedule_id", vo.getScheduleId());
        intent.putExtra("course_name", vo.getCourseName());
        intent.putExtra("coach_name", vo.getCoachName());
        intent.putExtra("location", vo.getLocation());
        intent.putExtra("start_time", formatTime(vo.getStartTime()));
        intent.putExtra("end_time", formatTime(vo.getEndTime()));
        intent.putExtra("status", vo.getStatus() != null ? vo.getStatus() : 1);
        intent.putExtra("create_time", formatTime(vo.getCreateTime()));
        startActivity(intent);
        finish();
    }
}
