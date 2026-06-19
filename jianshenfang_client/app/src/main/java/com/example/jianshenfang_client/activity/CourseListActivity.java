package com.example.jianshenfang_client.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.adapter.CourseVerticalAdapter;
import com.example.jianshenfang_client.api.RetrofitClient;
import com.example.jianshenfang_client.model.ApiResult;
import com.example.jianshenfang_client.model.Course;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;

public class CourseListActivity extends AppCompatActivity {

    private EditText etSearch;
    private RecyclerView rvCourses;
    private CourseVerticalAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_list);

        findViewById(R.id.tv_back).setOnClickListener(v -> finish());

        etSearch = findViewById(R.id.et_search);
        rvCourses = findViewById(R.id.rv_courses);

        rvCourses.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CourseVerticalAdapter(this);
        rvCourses.setAdapter(adapter);
        adapter.setOnItemClickListener(course -> {
            Intent intent = new Intent(this, CourseDetailActivity.class);
            intent.putExtra("course_id", course.getId());
            startActivity(intent);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                loadCourses(s.toString().trim());
            }
        });

        loadCourses("");
    }

    private void loadCourses(String keyword) {
        RetrofitClient.getApiService().getCourseList(keyword.isEmpty() ? null : keyword)
                .enqueue(new Callback<ApiResult<List<Course>>>() {
            @Override
            public void onResponse(Call<ApiResult<List<Course>>> call, Response<ApiResult<List<Course>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) {
                    adapter.setData(response.body().getData());
                }
            }

            @Override
            public void onFailure(Call<ApiResult<List<Course>>> call, Throwable t) {}
        });
    }
}
