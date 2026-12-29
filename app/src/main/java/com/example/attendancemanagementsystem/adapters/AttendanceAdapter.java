package com.example.attendancemanagementsystem.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.databinding.ItemAttendanceBinding;
import com.example.attendancemanagementsystem.models.Attendance;

import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder> {

    private List<Attendance> attendanceList;

    public AttendanceAdapter(List<Attendance> attendanceList) {
        this.attendanceList = attendanceList;
    }

    @NonNull
    @Override
    public AttendanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAttendanceBinding binding = ItemAttendanceBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new AttendanceViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendanceViewHolder holder, int position) {
        Attendance attendance = attendanceList.get(position);
        // Student name and subject would normally be joined in the query or fetched separately
        holder.binding.tvStudentName.setText(holder.itemView.getContext().getString(R.string.student_id_format, attendance.getStudentId()));
        holder.binding.tvSubject.setText(holder.itemView.getContext().getString(R.string.session_id_format, attendance.getSessionId()));
        holder.binding.tvStatus.setText(holder.itemView.getContext().getString(R.string.status_present_check_format, attendance.getStatus()));
        holder.binding.tvDateTime.setText(attendance.getMarkedAt());
    }

    @Override
    public int getItemCount() {
        return attendanceList.size();
    }

    public void updateList(List<Attendance> newList) {
        this.attendanceList = newList;
        notifyDataSetChanged();
    }

    static class AttendanceViewHolder extends RecyclerView.ViewHolder {
        ItemAttendanceBinding binding;
        AttendanceViewHolder(ItemAttendanceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
