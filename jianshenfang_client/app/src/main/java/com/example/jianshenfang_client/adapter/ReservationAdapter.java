package com.example.jianshenfang_client.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.model.ReservationVO;

import java.util.ArrayList;
import java.util.List;

public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ViewHolder> {

    private final Context context;
    private List<ReservationVO> data = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onClick(ReservationVO vo);
    }

    public ReservationAdapter(Context context) { this.context = context; }
    public void setOnItemClickListener(OnItemClickListener listener) { this.listener = listener; }
    public void setData(List<ReservationVO> data) {
        this.data = data != null ? data : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_reservation, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReservationVO r = data.get(position);
        holder.tvCourseName.setText(r.getCourseName());
        holder.tvCoach.setText("教练: " + r.getCoachName());
        holder.tvTime.setText("时间: " + r.getStartTime() + " ~ " + r.getEndTime());
        holder.tvLocation.setText("地点: " + r.getLocation());

        if (r.getStatus() == 1) {
            holder.tvStatus.setText("已预约");
            holder.tvStatus.setTextColor(context.getResources().getColor(R.color.success));
        } else if (r.getStatus() == 2) {
            holder.tvStatus.setText("已完成");
            holder.tvStatus.setTextColor(context.getResources().getColor(R.color.primary));
        } else {
            holder.tvStatus.setText("已取消");
            holder.tvStatus.setTextColor(context.getResources().getColor(R.color.text_secondary));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(r);
        });
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCourseName, tvStatus, tvCoach, tvTime, tvLocation;
        ViewHolder(View v) {
            super(v);
            tvCourseName = v.findViewById(R.id.tv_course_name);
            tvStatus = v.findViewById(R.id.tv_status);
            tvCoach = v.findViewById(R.id.tv_coach);
            tvTime = v.findViewById(R.id.tv_time);
            tvLocation = v.findViewById(R.id.tv_location);
        }
    }
}
