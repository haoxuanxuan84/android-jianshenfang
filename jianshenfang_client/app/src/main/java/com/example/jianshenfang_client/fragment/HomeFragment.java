package com.example.jianshenfang_client.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewpager2.widget.ViewPager2;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.activity.AnnouncementDetailActivity;
import com.example.jianshenfang_client.activity.CourseListActivity;
import com.example.jianshenfang_client.adapter.AnnouncementAdapter;
import com.example.jianshenfang_client.adapter.BannerAdapter;
import com.example.jianshenfang_client.adapter.CourseAdapter;
import com.example.jianshenfang_client.api.RetrofitClient;
import com.example.jianshenfang_client.config.BannerConfig;
import com.example.jianshenfang_client.model.Announcement;
import com.example.jianshenfang_client.model.ApiResult;
import com.example.jianshenfang_client.model.Course;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;

public class HomeFragment extends Fragment {

    private SwipeRefreshLayout swipeRefresh;
    private ViewPager2 viewPagerBanner;
    private RecyclerView rvHotCourses, rvAnnouncements;
    private TextView tvMoreCourse;

    private CourseAdapter courseAdapter;
    private AnnouncementAdapter announcementAdapter;

    private final Handler bannerHandler = new Handler(Looper.getMainLooper());
    private boolean bannerAutoScrollEnabled = false;

    private final Runnable bannerRunnable = new Runnable() {
        @Override
        public void run() {
            if (!bannerAutoScrollEnabled || viewPagerBanner == null || !isAdded()) {
                return;
            }
            RecyclerView.Adapter<?> adapter = viewPagerBanner.getAdapter();
            if (adapter == null) {
                bannerHandler.postDelayed(this, 3000);
                return;
            }
            int count = adapter.getItemCount();
            if (count > 1) {
                viewPagerBanner.setCurrentItem((viewPagerBanner.getCurrentItem() + 1) % count, true);
            }
            bannerHandler.postDelayed(this, 3000);
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        viewPagerBanner = view.findViewById(R.id.viewpager_banner);
        rvHotCourses = view.findViewById(R.id.rv_hot_courses);
        rvAnnouncements = view.findViewById(R.id.rv_announcements);
        tvMoreCourse = view.findViewById(R.id.tv_more_course);

        setupBanner();

        rvHotCourses.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvAnnouncements.setLayoutManager(new LinearLayoutManager(getContext()));

        courseAdapter = new CourseAdapter(getContext(), true);
        rvHotCourses.setAdapter(courseAdapter);
        courseAdapter.setOnItemClickListener(course -> {
            Intent intent = new Intent(getActivity(), com.example.jianshenfang_client.activity.CourseDetailActivity.class);
            intent.putExtra("course_id", course.getId());
            startActivity(intent);
        });

        announcementAdapter = new AnnouncementAdapter(getContext());
        rvAnnouncements.setAdapter(announcementAdapter);
        announcementAdapter.setOnItemClickListener(announcement -> {
            Intent intent = new Intent(getActivity(), AnnouncementDetailActivity.class);
            intent.putExtra("announcement_id", announcement.getId());
            startActivity(intent);
        });

        tvMoreCourse.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CourseListActivity.class);
            startActivity(intent);
        });

        swipeRefresh.setOnRefreshListener(this::loadData);
        loadData();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        startBannerAutoScroll();
    }

    @Override
    public void onPause() {
        stopBannerAutoScroll();
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        stopBannerAutoScroll();
        super.onDestroyView();
    }

    private void setupBanner() {
        if (BannerConfig.IMAGE_URLS.length == 0) {
            viewPagerBanner.setVisibility(View.GONE);
            return;
        }
        viewPagerBanner.setVisibility(View.VISIBLE);
        viewPagerBanner.setOffscreenPageLimit(Math.min(BannerConfig.IMAGE_URLS.length, 3));
        viewPagerBanner.setAdapter(new BannerAdapter(BannerConfig.IMAGE_URLS));
        viewPagerBanner.post(this::disableBannerNestedScrolling);
    }

    private void disableBannerNestedScrolling() {
        View child = viewPagerBanner.getChildAt(0);
        if (child instanceof RecyclerView) {
            RecyclerView rv = (RecyclerView) child;
            rv.setNestedScrollingEnabled(false);
            rv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        }
    }

    private void startBannerAutoScroll() {
        stopBannerAutoScroll();
        if (BannerConfig.IMAGE_URLS.length <= 1 || viewPagerBanner == null || !isResumed()) {
            return;
        }
        bannerAutoScrollEnabled = true;
        viewPagerBanner.post(() -> bannerHandler.postDelayed(bannerRunnable, 3000));
    }

    private void stopBannerAutoScroll() {
        bannerAutoScrollEnabled = false;
        bannerHandler.removeCallbacks(bannerRunnable);
    }

    private void loadData() {
        loadCourses();
        loadAnnouncements();
        swipeRefresh.setRefreshing(false);
    }

    private void loadCourses() {
        RetrofitClient.getApiService().getCourseList(null).enqueue(new Callback<ApiResult<List<Course>>>() {
            @Override
            public void onResponse(Call<ApiResult<List<Course>>> call, Response<ApiResult<List<Course>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) {
                    courseAdapter.setData(response.body().getData());
                }
            }

            @Override
            public void onFailure(Call<ApiResult<List<Course>>> call, Throwable t) {}
        });
    }

    private void loadAnnouncements() {
        RetrofitClient.getApiService().getAnnouncementList().enqueue(new Callback<ApiResult<List<Announcement>>>() {
            @Override
            public void onResponse(Call<ApiResult<List<Announcement>>> call, Response<ApiResult<List<Announcement>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getCode() == 200) {
                    announcementAdapter.setData(response.body().getData());
                }
            }

            @Override
            public void onFailure(Call<ApiResult<List<Announcement>>> call, Throwable t) {}
        });
    }
}
