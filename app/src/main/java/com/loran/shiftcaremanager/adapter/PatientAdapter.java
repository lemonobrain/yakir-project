package com.loran.shiftcaremanager.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.loran.shiftcaremanager.databinding.ItemPatientBinding;
import com.loran.shiftcaremanager.model.Patient;

import java.util.ArrayList;
import java.util.List;

public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.PatientViewHolder> {

    private List<Patient> patients = new ArrayList<>();
    private OnPatientClickListener clickListener;
    private OnPatientLongClickListener longClickListener;

    public interface OnPatientClickListener {
        void onPatientClick(Patient patient);
    }

    public interface OnPatientLongClickListener {
        void onPatientLongClick(Patient patient);
    }

    public void setOnPatientClickListener(OnPatientClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnPatientLongClickListener(OnPatientLongClickListener listener) {
        this.longClickListener = listener;
    }

    public void setPatients(List<Patient> patients) {
        this.patients = patients;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PatientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPatientBinding binding = ItemPatientBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );

        return new PatientViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PatientViewHolder holder, int position) {
        Patient patient = patients.get(position);
        holder.bind(patient);
    }

    @Override
    public int getItemCount() {
        return patients == null ? 0 : patients.size();
    }

    class PatientViewHolder extends RecyclerView.ViewHolder {

        private final ItemPatientBinding binding;

        public PatientViewHolder(ItemPatientBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Patient patient) {
            binding.tvPatientName.setText(patient.getFullName());
            binding.tvPatientRoom.setText("Room: " + patient.getRoomNumber());
            binding.tvPatientRisk.setText("Risk level: " + patient.getRiskLevel());
            binding.tvPatientNotes.setText("Notes: " + patient.getNotes());

            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onPatientClick(patient);
                }
            });

            binding.getRoot().setOnLongClickListener(v -> {
                if (longClickListener != null) {
                    longClickListener.onPatientLongClick(patient);
                }
                return true;
            });
        }
    }
}