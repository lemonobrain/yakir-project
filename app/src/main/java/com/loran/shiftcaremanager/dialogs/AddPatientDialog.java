package com.loran.shiftcaremanager.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.loran.shiftcaremanager.databinding.DialogAddPatientBinding;
import com.loran.shiftcaremanager.model.Patient;

public class AddPatientDialog extends DialogFragment {

    private DialogAddPatientBinding binding;
    private OnPatientSavedListener listener;
    private Patient patientToEdit;

    public interface OnPatientSavedListener {
        void onPatientSaved(Patient patient);
    }

    public void setOnPatientSavedListener(OnPatientSavedListener listener) {
        this.listener = listener;
    }

    public void setPatientToEdit(Patient patient) {
        this.patientToEdit = patient;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        binding = DialogAddPatientBinding.inflate(requireActivity().getLayoutInflater());

        if (patientToEdit != null) {
            binding.etFullName.setText(patientToEdit.getFullName());
            binding.etRoomNumber.setText(patientToEdit.getRoomNumber());
            binding.etAge.setText(String.valueOf(patientToEdit.getAge()));
            binding.etRiskLevel.setText(patientToEdit.getRiskLevel());
            binding.etNotes.setText(patientToEdit.getNotes());
        }

        String title = patientToEdit == null ? "Add Patient" : "Edit Patient";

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
                    .setOnClickListener(v -> savePatient());
        }
    }

    private void savePatient() {
        String fullName = binding.etFullName.getText().toString().trim();
        String roomNumber = binding.etRoomNumber.getText().toString().trim();
        String ageText = binding.etAge.getText().toString().trim();
        String riskLevel = binding.etRiskLevel.getText().toString().trim();
        String notes = binding.etNotes.getText().toString().trim();

        if (TextUtils.isEmpty(fullName)) {
            binding.etFullName.setError("Name is required");
            return;
        }

        if (TextUtils.isEmpty(roomNumber)) {
            binding.etRoomNumber.setError("Room number is required");
            return;
        }

        if (TextUtils.isEmpty(ageText)) {
            binding.etAge.setError("Age is required");
            return;
        }

        if (TextUtils.isEmpty(riskLevel)) {
            binding.etRiskLevel.setError("Risk level is required");
            return;
        }

        int age;

        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            binding.etAge.setError("Age must be a number");
            return;
        }

        Patient patient;

        if (patientToEdit == null) {
            patient = new Patient(fullName, roomNumber, age, riskLevel, notes);
        } else {
            patient = patientToEdit;
            patient.setFullName(fullName);
            patient.setRoomNumber(roomNumber);
            patient.setAge(age);
            patient.setRiskLevel(riskLevel);
            patient.setNotes(notes);
        }

        if (listener != null) {
            listener.onPatientSaved(patient);
        }

        Toast.makeText(requireContext(), "Patient saved", Toast.LENGTH_SHORT).show();
        dismiss();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}