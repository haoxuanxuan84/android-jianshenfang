package com.example.jianshenfang_client.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.activity.CourseDetailActivity;
import com.example.jianshenfang_client.adapter.CourseVerticalAdapter;
import com.example.jianshenfang_client.api.RetrofitClient;
import com.example.jianshenfang_client.model.ApiResult;
import com.example.jianshenfang_client.model.Course;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;

public class CourseTabFragment extends Fragment {

    private EditText etSearch;
    private RecyclerView rvCourses;
    private CourseVerticalAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_course_tab, container, false);

        etSearch = view.findViewById(R.id.et_search);
        rvCourses = view.findViewById(R.id.rv_courses);

        rvCourses.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new CourseVerticalAdapter(getContext());
        rvCourses.setAdapter(adapter);
        adapter.setOnItemClickListener(course -> {
            Intent intent = new Intent(getActivity(), CourseDetailActivity.class);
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

        return view;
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
