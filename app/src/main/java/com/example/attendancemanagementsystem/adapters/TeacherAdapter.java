package com.example.attendancemanagementsystem.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.databinding.ItemTeacherBinding;

import java.util.List;
import java.util.Map;

public class TeacherAdapter extends RecyclerView.Adapter<TeacherAdapter.TeacherViewHolder> {

    private List<Map<String, Object>> teachers;

    public TeacherAdapter(List<Map<String, Object>> teachers) {
        this.teachers = teachers;
    }

    @NonNull
    @Override
    public TeacherViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTeacherBinding binding = ItemTeacherBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new TeacherViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TeacherViewHolder holder, int position) {
        Map<String, Object> teacher = teachers.get(position);
        holder.binding.tvTeacherName.setText(String.valueOf(teacher.get("name")));
        holder.binding.tvRole.setText(holder.itemView.getContext().getString(R.string.teacher_id_format, String.valueOf(teacher.get("id"))));
    }

    @Override
    public int getItemCount() {
        return teachers.size();
    }

    public void updateList(List<Map<String, Object>> newList) {
        this.teachers = newList;
        notifyDataSetChanged();
    }

    static class TeacherViewHolder extends RecyclerView.ViewHolder {
        ItemTeacherBinding binding;
        TeacherViewHolder(ItemTeacherBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
