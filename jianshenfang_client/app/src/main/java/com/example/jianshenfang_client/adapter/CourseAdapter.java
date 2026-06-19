package com.example.jianshenfang_client.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.jianshenfang_client.R;
import com.example.jianshenfang_client.config.CourseImageConfig;
import com.example.jianshenfang_client.model.Course;
import com.example.jianshenfang_client.utils.ImageLoader;

import java.util.ArrayList;
import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.ViewHolder> {

    private final Context context;
    private final boolean horizontal;
    private List<Course> data = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onClick(Course course);
    }

    public CourseAdapter(Context context, boolean horizontal) {
        this.context = context;
        this.horizontal = horizontal;
    }

    public void setOnItemClickListener(OnItemClickListener listener) { this.listener = listener; }

    public void setData(List<Course> data) {
        this.data = data != null ? data : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = horizontal ? R.layout.item_course : R.layout.item_course_vertical;
        return new ViewHolder(LayoutInflater.from(context).inflate(layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Course c = data.get(position);
        holder.tvName.setText(c.getName());
        holder.tvDuration.setText(c.getDuration() + "分钟");
        String diff = c.getDifficulty() == 1 ? "初级" : c.getDifficulty() == 2 ? "中级" : "高级";
        holder.tvDifficulty.setText(diff);
        holder.tvCalorie.setText("消耗" + c.getCalorie() + "千卡");

        ImageLoader.load(context,
                CourseImageConfig.resolveCoverImage(c.getId(), c.getCoverImage()),
                holder.ivCover);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(c);
        });
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvName, tvDuration, tvDifficulty, tvCalorie;

        ViewHolder(View v) {
            super(v);
            ivCover = v.findViewById(R.id.iv_cover);
            tvName = v.findViewById(R.id.tv_name);
            tvDuration = v.findViewById(R.id.tv_duration);
            tvDifficulty = v.findViewById(R.id.tv_difficulty);
            tvCalorie = v.findViewById(R.id.tv_calorie);
        }
    }
}
