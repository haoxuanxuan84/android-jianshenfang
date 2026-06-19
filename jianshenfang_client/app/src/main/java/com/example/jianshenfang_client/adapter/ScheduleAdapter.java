package com.example.jianshenfang_client.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.model.ScheduleVO;

import java.util.ArrayList;
import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ViewHolder> {

    private final Context context;
    private List<ScheduleVO> data = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onClick(ScheduleVO schedule);
    }

    public ScheduleAdapter(Context context) { this.context = context; }
    public void setOnItemClickListener(OnItemClickListener listener) { this.listener = listener; }
    public void setData(List<ScheduleVO> data) {
        this.data = data != null ? data : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_schedule, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ScheduleVO s = data.get(position);
        holder.tvCoach.setText(s.getCoachName());
        holder.tvTime.setText(s.getStartTime() + " ~ " + s.getEndTime());
        holder.tvLocation.setText(s.getLocation());
        holder.tvCapacity.setText(s.getCurrentCount() + "/" + s.getMaxCapacity());

        if (s.getCurrentCount() >= s.getMaxCapacity()) {
            holder.tvStatus.setText("已满");
            holder.tvStatus.setTextColor(context.getResources().getColor(R.color.danger));
        } else {
            holder.tvStatus.setText("可预约");
            holder.tvStatus.setTextColor(context.getResources().getColor(R.color.success));
        }

        holder.itemView.setBackgroundResource(holder.itemView.isSelected()
                ? R.drawable.button_primary : R.drawable.card_bg);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(s);
            notifyDataSetChanged();
        });
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCoach, tvTime, tvLocation, tvCapacity, tvStatus;
        ViewHolder(View v) {
            super(v);
            tvCoach = v.findViewById(R.id.tv_coach_name);
            tvTime = v.findViewById(R.id.tv_time);
            tvLocation = v.findViewById(R.id.tv_location);
            tvCapacity = v.findViewById(R.id.tv_capacity);
            tvStatus = v.findViewById(R.id.tv_status);
        }
    }
}
