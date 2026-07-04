package com.loran.shiftcaremanager.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.loran.shiftcaremanager.databinding.DialogAddShiftTaskBinding;
import com.loran.shiftcaremanager.model.Patient;
import com.loran.shiftcaremanager.model.ShiftTask;

import java.util.ArrayList;
import java.util.List;

public class AddShiftTaskDialog extends DialogFragment {

    private DialogAddShiftTaskBinding binding;
    private OnTaskSavedListener listener;
    private List<Patient> patients = new ArrayList<>();
    private ShiftTask taskToEdit;

    public interface OnTaskSavedListener {
        void onTaskSaved(ShiftTask task);
    }

    public void setOnTaskSavedListener(OnTaskSavedListener listener) {
        this.listener = listener;
    }

    public void setPatients(List<Patient> patients) {
        if (patients != null) {
            this.patients = patients;
        }
    }

    public void setTaskToEdit(ShiftTask taskToEdit) {
        this.taskToEdit = taskToEdit;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        binding = DialogAddShiftTaskBinding.inflate(requireActivity().getLayoutInflater());

        setupPatientSpinner();

        if (taskToEdit != null) {
            binding.etTaskTitle.setText(taskToEdit.getTitle());
            binding.etTaskDescription.setText(taskToEdit.getDescription());
            selectPatientInSpinner(taskToEdit.getPatientId());
        }

        String title = taskToEdit == null ? "Add Task" : "Edit Task";

        return new MaterialAlertDialogBuilder(requireActivity())
                .setTitle(title)
                .setView(binding.getRoot())
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();
    }

    private void setupPatientSpinner() {
        List<String> patientNames = new ArrayList<>();

        if (patients.isEmpty()) {
            patientNames.add("Add a patient first");
        } else {
            for (Patient patient : patients) {
                patientNames.add(patient.getFullName() + " - Room " + patient.getRoomNumber());
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                patientNames
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerPatient.setAdapter(adapter);
    }

    private void selectPatientInSpinner(int patientId) {
        if (patients.isEmpty()) {
            return;
        }

        for (int i = 0; i < patients.size(); i++) {
            if (patients.get(i).getId() == patientId) {
                binding.spinnerPatient.setSelection(i);
                return;
            }
        }
    }

    @Override
    public void onStart() {
        super.onStart();

        Dialog dialog = getDialog();

        if (dialog != null) {
            ((androidx.appcompat.app.AlertDialog) dialog)
                    .getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> saveTask());
        }
    }

    private void saveTask() {
        if (patients.isEmpty()) {
            Toast.makeText(requireContext(), "Please add a patient first", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = binding.etTaskTitle.getText().toString().trim();
        String description = binding.etTaskDescription.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            binding.etTaskTitle.setError("Task title is required");
            return;
        }

        if (TextUtils.isEmpty(description)) {
            binding.etTaskDescription.setError("Task description is required");
            return;
        }

        int selectedPosition = binding.spinnerPatient.getSelectedItemPosition();
        int patientId = patients.get(selectedPosition).getId();

        ShiftTask task;

        if (taskToEdit == null) {
            task = new ShiftTask(
                    patientId,
                    "",
                    title,
                    description,
                    "",
                    false
            );
        } else {
            task = taskToEdit;
            task.setPatientId(patientId);
            task.setTitle(title);
            task.setDescription(description);
        }

        if (listener != null) {
            listener.onTaskSaved(task);
        }

        Toast.makeText(requireContext(), "Task saved", Toast.LENGTH_SHORT).show();
        dismiss();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}