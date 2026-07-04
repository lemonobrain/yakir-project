package com.loran.shiftcaremanager.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.loran.shiftcaremanager.databinding.ItemShiftTaskBinding;
import com.loran.shiftcaremanager.model.ShiftTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class ShiftTaskAdapter extends RecyclerView.Adapter<ShiftTaskAdapter.ShiftTaskViewHolder> {

    private List<ShiftTask> tasks = new ArrayList<>();
    private Map<Integer, String> patientNameMap = new HashMap<>();

    private OnTaskClickListener clickListener;
    private OnTaskCheckedListener checkedListener;
    private OnTaskLongClickListener longClickListener;

    public interface OnTaskClickListener {
        void onTaskClick(ShiftTask task);
    }

    public interface OnTaskCheckedListener {
        void onTaskChecked(ShiftTask task, boolean isChecked);
    }

    public interface OnTaskLongClickListener {
        void onTaskLongClick(ShiftTask task);
    }

    public void setOnTaskClickListener(OnTaskClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnTaskCheckedListener(OnTaskCheckedListener listener) {
        this.checkedListener = listener;
    }

    public void setOnTaskLongClickListener(OnTaskLongClickListener listener) {
        this.longClickListener = listener;
    }

    public void setPatientNameMap(Map<Integer, String> patientNameMap) {
        if (patientNameMap != null) {
            this.patientNameMap = patientNameMap;
        }
    }

    public void setTasks(List<ShiftTask> tasks) {
        this.tasks = tasks;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ShiftTaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemShiftTaskBinding binding = ItemShiftTaskBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );

        return new ShiftTaskViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ShiftTaskViewHolder holder, int position) {
        ShiftTask task = tasks.get(position);
        holder.bind(task);
    }

    @Override
    public int getItemCount() {
        return tasks == null ? 0 : tasks.size();
    }

    class ShiftTaskViewHolder extends RecyclerView.ViewHolder {

        private final ItemShiftTaskBinding binding;

        public ShiftTaskViewHolder(ItemShiftTaskBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ShiftTask task) {
            binding.checkTaskCompleted.setOnCheckedChangeListener(null);

            binding.checkTaskCompleted.setText(task.getTitle());
            binding.checkTaskCompleted.setChecked(task.isCompleted());

            String patientName = patientNameMap.get(task.getPatientId());

            if (patientName == null || patientName.trim().isEmpty()) {
                patientName = "No patient selected";
            }

            binding.tvTaskPatient.setText("Patient: " + patientName);
            binding.tvTaskDescription.setText(task.getDescription());

            binding.checkTaskCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (checkedListener != null) {
                    checkedListener.onTaskChecked(task, isChecked);
                }
            });

            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onTaskClick(task);
                }
            });

            binding.getRoot().setOnLongClickListener(v -> {
                if (longClickListener != null) {
                    longClickListener.onTaskLongClick(task);
                }
                return true;
            });
        }
    }
}