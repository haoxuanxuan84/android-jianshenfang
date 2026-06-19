package com.example.jianshenfang_client.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.activity.ReservationDetailActivity;
import com.example.jianshenfang_client.adapter.ReservationAdapter;
import com.example.jianshenfang_client.api.RetrofitClient;
import com.example.jianshenfang_client.model.ApiResult;
import com.example.jianshenfang_client.model.ReservationVO;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;

public class ReservationTabFragment extends Fragment {

    private TextView tabAll, tabBooked, tabCompleted, tabCancelled;
    private RecyclerView rvReservations;
    private ReservationAdapter adapter;
    private int currentStatus = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reservation_tab, container, false);

        tabAll = view.findViewById(R.id.tab_all);
        tabBooked = view.findViewById(R.id.tab_booked);
        tabCompleted = view.findViewById(R.id.tab_completed);
        tabCancelled = view.findViewById(R.id.tab_cancelled);
        rvReservations = view.findViewById(R.id.rv_reservations);

        rvReservations.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ReservationAdapter(getContext());
        rvReservations.setAdapter(adapter);

        adapter.setOnItemClickListener(vo -> {
            Intent intent = new Intent(getActivity(), ReservationDetailActivity.class);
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

        tabAll.setOnClickListener(v -> { currentStatus = 0; updateTabs(); loadReservations(); });
        tabBooked.setOnClickListener(v -> { currentStatus = 1; updateTabs(); loadReservations(); });
        tabCompleted.setOnClickListener(v -> { currentStatus = 2; updateTabs(); loadReservations(); });
        tabCancelled.setOnClickListener(v -> { currentStatus = 3; updateTabs(); loadReservations(); });

        loadReservations();

        return view;
    }

    private void updateTabs() {
        tabAll.setTextColor(currentStatus == 0 ? getResources().getColor(R.color.primary) : getResources().getColor(R.color.text_secondary));
        tabBooked.setTextColor(currentStatus == 1 ? getResources().getColor(R.color.primary) : getResources().getColor(R.color.text_secondary));
        tabCompleted.setTextColor(currentStatus == 2 ? getResources().getColor(R.color.primary) : getResources().getColor(R.color.text_secondary));
        tabCancelled.setTextColor(currentStatus == 3 ? getResources().getColor(R.color.primary) : getResources().getColor(R.color.text_secondary));
    }

    private void loadReservations() {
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
