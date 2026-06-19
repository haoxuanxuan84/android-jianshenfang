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
import com.bumptech.glide.Glide;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.activity.AboutActivity;
import com.example.jianshenfang_client.activity.LoginActivity;
import com.example.jianshenfang_client.activity.ProfileActivity;
import com.example.jianshenfang_client.api.RetrofitClient;
import com.example.jianshenfang_client.model.ApiResult;
import com.example.jianshenfang_client.model.ReservationVO;
import com.example.jianshenfang_client.utils.TokenManager;
import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;

public class ProfileTabFragment extends Fragment {

    private CircleImageView ivAvatar;
    private TextView tvUsername, tvCountBooked, tvCountCompleted;
    private TextView tvEditProfile, tvAbout, btnLogout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile_tab, container, false);

        ivAvatar = view.findViewById(R.id.iv_avatar);
        tvUsername = view.findViewById(R.id.tv_username);
        tvCountBooked = view.findViewById(R.id.tv_count_booked);
        tvCountCompleted = view.findViewById(R.id.tv_count_completed);
        tvEditProfile = view.findViewById(R.id.tv_edit_profile);
        tvAbout = view.findViewById(R.id.tv_about);
        btnLogout = view.findViewById(R.id.btn_logout);

        TokenManager tm = TokenManager.getInstance(getContext());
        tvUsername.setText(tm.getUsername());
        String avatar = tm.getAvatar();
        if (avatar != null && !avatar.isEmpty()) {
            Glide.with(this).load(RetrofitClient.getBaseUrl() + avatar).placeholder(R.drawable.button_white).into(ivAvatar);
        }

        tvEditProfile.setOnClickListener(v -> startActivity(new Intent(getActivity(), ProfileActivity.class)));
        tvAbout.setOnClickListener(v -> startActivity(new Intent(getActivity(), AboutActivity.class)));
        btnLogout.setOnClickListener(v -> {
            tm.clear();
            startActivity(new Intent(getActivity(), LoginActivity.class));
            if (getActivity() != null) getActivity().finish();
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStats();
    }

    private void loadStats() {
        RetrofitClient.getApiService().getMyReservations(0).enqueue(new Callback<ApiResult<List<ReservationVO>>>() {
            @Override
            public void onResponse(Call<ApiResult<List<ReservationVO>>> call, Response<ApiResult<List<ReservationVO>>> response) {
                if (!isAdded() || response.body() == null || response.body().getCode() != 200) {
                    return;
                }
                int bookedCount = 0;
                int completedCount = 0;
                for (ReservationVO reservation : response.body().getData()) {
                    Integer status = reservation.getStatus();
                    if (status != null && status != 0) {
                        bookedCount++;
                    }
                    if (status != null && status == 2) {
                        completedCount++;
                    }
                }
                tvCountBooked.setText(String.valueOf(bookedCount));
                tvCountCompleted.setText(String.valueOf(completedCount));
            }

            @Override
            public void onFailure(Call<ApiResult<List<ReservationVO>>> call, Throwable t) {}
        });
    }
}
