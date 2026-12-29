package com.example.attendancemanagementsystem.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attendancemanagementsystem.R;
import com.example.attendancemanagementsystem.databinding.ItemStudentBinding;
import com.example.attendancemanagementsystem.models.Student;

import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private List<Student> students;
    private OnStudentClickListener listener;

    public interface OnStudentClickListener {
        void onStudentClick(Student student);
    }

    public StudentAdapter(List<Student> students, OnStudentClickListener listener) {
        this.students = students;
        this.listener = listener;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStudentBinding binding = ItemStudentBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new StudentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = students.get(position);
        holder.binding.tvStudentName.setText(student.getName());
        holder.binding.tvRollNo.setText(holder.itemView.getContext().getString(R.string.roll_no_format, student.getRollNumber()));
        holder.binding.tvClassSection.setText(holder.itemView.getContext().getString(R.string.class_section_format, student.getClassId(), student.getSection()));
        // Attendance percentage is a placeholder here
        holder.binding.tvAttendancePercent.setText("92%");
        
        holder.itemView.setOnClickListener(v -> listener.onStudentClick(student));
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    public void updateList(List<Student> newList) {
        this.students = newList;
        notifyDataSetChanged();
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        ItemStudentBinding binding;
        StudentViewHolder(ItemStudentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
