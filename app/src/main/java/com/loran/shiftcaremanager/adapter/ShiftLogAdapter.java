package com.loran.shiftcaremanager.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.loran.shiftcaremanager.databinding.ItemShiftLogBinding;
import com.loran.shiftcaremanager.model.ShiftLog;

import java.util.ArrayList;
import java.util.List;

public class ShiftLogAdapter extends RecyclerView.Adapter<ShiftLogAdapter.ShiftLogViewHolder> {

    private List<ShiftLog> shiftLogs = new ArrayList<>();
    private OnShiftLogClickListener clickListener;
    private OnShiftLogLongClickListener longClickListener;

    public interface OnShiftLogClickListener {
        void onShiftLogClick(ShiftLog shiftLog);
    }

    public interface OnShiftLogLongClickListener {
        void onShiftLogLongClick(ShiftLog shiftLog);
    }

    public void setOnShiftLogClickListener(OnShiftLogClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnShiftLogLongClickListener(OnShiftLogLongClickListener listener) {
        this.longClickListener = listener;
    }

    public void setShiftLogs(List<ShiftLog> shiftLogs) {
        this.shiftLogs = shiftLogs;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ShiftLogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemShiftLogBinding binding = ItemShiftLogBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );

        return new ShiftLogViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ShiftLogViewHolder holder, int position) {
        ShiftLog shiftLog = shiftLogs.get(position);
        holder.bind(shiftLog);
    }

    @Override
    public int getItemCount() {
        return shiftLogs == null ? 0 : shiftLogs.size();
    }

    class ShiftLogViewHolder extends RecyclerView.ViewHolder {

        private final ItemShiftLogBinding binding;

        public ShiftLogViewHolder(ItemShiftLogBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ShiftLog shiftLog) {
            binding.tvShiftDate.setText("Date: " + shiftLog.getShiftDate());
            binding.tvShiftTime.setText("Time: " + shiftLog.getStartTime() + " - " + shiftLog.getEndTime());
            binding.tvShiftDuration.setText("Duration: " + calculateDuration(shiftLog.getStartTime(), shiftLog.getEndTime()));
            binding.tvShiftStaff.setText("Staff: " + shiftLog.getStaffEmail());

            if (shiftLog.getNotes() == null || shiftLog.getNotes().trim().isEmpty()) {
                binding.tvShiftNotes.setText("Notes: No notes");
            } else {
                binding.tvShiftNotes.setText("Notes: " + shiftLog.getNotes());
            }

            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onShiftLogClick(shiftLog);
                }
            });

            binding.getRoot().setOnLongClickListener(v -> {
                if (longClickListener != null) {
                    longClickListener.onShiftLogLongClick(shiftLog);
                }

                return true;
            });
        }
    }

    private String calculateDuration(String startTime, String endTime) {
        int startMinutes = timeToMinutes(startTime);
        int endMinutes = timeToMinutes(endTime);

        if (startMinutes == -1 || endMinutes == -1) {
            return "Unknown";
        }

        int durationMinutes = endMinutes - startMinutes;

        if (durationMinutes < 0) {
            durationMinutes += 24 * 60;
        }

        int hours = durationMinutes / 60;
        int minutes = durationMinutes % 60;

        if (hours == 0) {
            return minutes + " minutes";
        }

        if (minutes == 0) {
            return hours + " hours";
        }

        return hours + " hours and " + minutes + " minutes";
    }

    private int timeToMinutes(String time) {
        try {
            String[] parts = time.split(":");
            int hours = Integer.parseInt(parts[0]);
            int minutes = Integer.parseInt(parts[1]);

            return hours * 60 + minutes;
        } catch (Exception e) {
            return -1;
        }
    }
}