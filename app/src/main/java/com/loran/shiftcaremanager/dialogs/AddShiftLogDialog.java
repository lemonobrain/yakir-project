package com.loran.shiftcaremanager.dialogs;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.loran.shiftcaremanager.databinding.DialogAddShiftLogBinding;
import com.loran.shiftcaremanager.model.ShiftLog;

import java.util.Calendar;
import java.util.Locale;

public class AddShiftLogDialog extends DialogFragment {

    private DialogAddShiftLogBinding binding;
    private OnShiftLogSavedListener listener;
    private ShiftLog shiftLogToEdit;

    private String selectedDate = "";
    private String selectedStartTime = "";
    private String selectedEndTime = "";

    public interface OnShiftLogSavedListener {
        void onShiftLogSaved(ShiftLog shiftLog);
    }

    public void setOnShiftLogSavedListener(OnShiftLogSavedListener listener) {
        this.listener = listener;
    }

    public void setShiftLogToEdit(ShiftLog shiftLogToEdit) {
        this.shiftLogToEdit = shiftLogToEdit;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        binding = DialogAddShiftLogBinding.inflate(requireActivity().getLayoutInflater());

        if (shiftLogToEdit != null) {
            selectedDate = shiftLogToEdit.getShiftDate();
            selectedStartTime = shiftLogToEdit.getStartTime();
            selectedEndTime = shiftLogToEdit.getEndTime();

            binding.btnSelectDate.setText("Date: " + selectedDate);
            binding.btnSelectStartTime.setText("Start: " + selectedStartTime);
            binding.btnSelectEndTime.setText("End: " + selectedEndTime);
            binding.etShiftNotes.setText(shiftLogToEdit.getNotes());
        }

        binding.btnSelectDate.setOnClickListener(v -> openDatePicker());
        binding.btnSelectStartTime.setOnClickListener(v -> openTimePicker(true));
        binding.btnSelectEndTime.setOnClickListener(v -> openTimePicker(false));

        String title = shiftLogToEdit == null ? "Add Shift" : "Edit Shift";

        return new MaterialAlertDialogBuilder(requireActivity())
                .setTitle(title)
                .setView(binding.getRoot())
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();
    }

    @Override
    public void onStart() {
        super.onStart();

        Dialog dialog = getDialog();

        if (dialog != null) {
            ((androidx.appcompat.app.AlertDialog) dialog)
                    .getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> saveShiftLog());
        }
    }

    private void openDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    selectedDate = String.format(
                            Locale.getDefault(),
                            "%02d/%02d/%04d",
                            dayOfMonth,
                            month + 1,
                            year
                    );

                    binding.btnSelectDate.setText("Date: " + selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    private void openTimePicker(boolean isStartTime) {
        Calendar calendar = Calendar.getInstance();

        TimePickerDialog dialog = new TimePickerDialog(
                requireContext(),
                (view, hourOfDay, minute) -> {
                    String selectedTime = String.format(
                            Locale.getDefault(),
                            "%02d:%02d",
                            hourOfDay,
                            minute
                    );

                    if (isStartTime) {
                        selectedStartTime = selectedTime;
                        binding.btnSelectStartTime.setText("Start: " + selectedStartTime);
                    } else {
                        selectedEndTime = selectedTime;
                        binding.btnSelectEndTime.setText("End: " + selectedEndTime);
                    }
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );

        dialog.show();
    }

    private void saveShiftLog() {
        String notes = binding.etShiftNotes.getText().toString().trim();

        if (selectedDate.isEmpty()) {
            Toast.makeText(requireContext(), "Please select date", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedStartTime.isEmpty()) {
            Toast.makeText(requireContext(), "Please select start time", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedEndTime.isEmpty()) {
            Toast.makeText(requireContext(), "Please select end time", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValidShiftDuration(selectedStartTime, selectedEndTime)) {
            Toast.makeText(requireContext(), "Shift duration must be more than 0 minutes", Toast.LENGTH_SHORT).show();
            return;
        }

        ShiftLog shiftLog;

        if (shiftLogToEdit == null) {
            shiftLog = new ShiftLog("", "", selectedDate, selectedStartTime, selectedEndTime, notes);
        } else {
            shiftLog = shiftLogToEdit;
            shiftLog.setShiftDate(selectedDate);
            shiftLog.setStartTime(selectedStartTime);
            shiftLog.setEndTime(selectedEndTime);
            shiftLog.setNotes(notes);
        }

        if (listener != null) {
            listener.onShiftLogSaved(shiftLog);
        }

        dismiss();
    }

    private boolean isValidShiftDuration(String startTime, String endTime) {
        int startMinutes = timeToMinutes(startTime);
        int endMinutes = timeToMinutes(endTime);

        if (startMinutes == -1 || endMinutes == -1) {
            return false;
        }

        int durationMinutes = endMinutes - startMinutes;

        if (durationMinutes < 0) {
            durationMinutes += 24 * 60;
        }

        return durationMinutes > 0;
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

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}