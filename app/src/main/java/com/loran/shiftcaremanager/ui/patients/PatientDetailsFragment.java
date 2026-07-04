package com.loran.shiftcaremanager.ui.patients;

import com.loran.shiftcaremanager.dao.ShiftTaskDao;
import com.loran.shiftcaremanager.model.ShiftTask;

import java.util.List;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.loran.shiftcaremanager.dao.PatientDao;
import com.loran.shiftcaremanager.database.AppDatabase;
import com.loran.shiftcaremanager.databinding.FragmentPatientDetailsBinding;
import com.loran.shiftcaremanager.dialogs.AddPatientDialog;
import com.loran.shiftcaremanager.model.Patient;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PatientDetailsFragment extends Fragment {

    private FragmentPatientDetailsBinding binding;
    private PatientDao patientDao;
    private ExecutorService executor;
    private Patient currentPatient;
    private int patientId;
    private ShiftTaskDao shiftTaskDao;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentPatientDetailsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        executor = Executors.newSingleThreadExecutor();

        AppDatabase database = AppDatabase.getInstance(requireContext());
        patientDao = database.patientDao();
        shiftTaskDao = database.shiftTaskDao();

        if (getArguments() != null) {
            patientId = getArguments().getInt("patientId", -1);
        }

        if (patientId == -1) {
            Toast.makeText(requireContext(), "Patient not found", Toast.LENGTH_SHORT).show();
            NavHostFragment.findNavController(this).navigateUp();
            return;
        }

        binding.btnBackToPatients.setOnClickListener(v -> {
            NavHostFragment.findNavController(this).navigateUp();
        });

        binding.btnEditPatientDetails.setOnClickListener(v -> {
            if (currentPatient != null) {
                showEditPatientDialog(currentPatient);
            }
        });

        loadPatient();
    }

    private void loadPatient() {
        executor.execute(() -> {
            Patient patient = patientDao.getPatientById(patientId);

            requireActivity().runOnUiThread(() -> {
                if (binding == null) {
                    return;
                }

                if (patient == null) {
                    Toast.makeText(requireContext(), "Patient not found", Toast.LENGTH_SHORT).show();
                    NavHostFragment.findNavController(this).navigateUp();
                    return;
                }

                currentPatient = patient;
                showPatientDetails(patient);
                loadPatientTasks(patient.getId());
            });
        });
    }
    private void loadPatientTasks(int patientId) {
        executor.execute(() -> {
            List<ShiftTask> tasks = shiftTaskDao.getTasksByPatientId(patientId);

            requireActivity().runOnUiThread(() -> {
                if (binding == null) {
                    return;
                }

                if (tasks.isEmpty()) {
                    binding.tvPatientTasksList.setText("No tasks for this patient yet");
                    return;
                }

                StringBuilder builder = new StringBuilder();

                for (ShiftTask task : tasks) {
                    builder.append("• ")
                            .append(task.getTitle())
                            .append("\n")
                            .append("  ")
                            .append(task.getDescription())
                            .append("\n")
                            .append("  Status: ")
                            .append(task.isCompleted() ? "Completed" : "Open")
                            .append("\n\n");
                }

                binding.tvPatientTasksList.setText(builder.toString());
            });
        });
    }

    private void showPatientDetails(Patient patient) {
        binding.tvDetailsName.setText("Name: " + patient.getFullName());
        binding.tvDetailsRoom.setText("Room: " + patient.getRoomNumber());
        binding.tvDetailsAge.setText("Age: " + patient.getAge());
        binding.tvDetailsRisk.setText("Risk level: " + patient.getRiskLevel());
        binding.tvDetailsNotes.setText("Notes: " + patient.getNotes());
    }

    private void showEditPatientDialog(Patient patientToEdit) {
        AddPatientDialog dialog = new AddPatientDialog();
        dialog.setPatientToEdit(patientToEdit);

        dialog.setOnPatientSavedListener(updatedPatient -> {
            executor.execute(() -> {
                patientDao.updatePatient(updatedPatient);

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Patient updated", Toast.LENGTH_SHORT).show();
                    loadPatient();
                });
            });
        });

        dialog.show(getChildFragmentManager(), "EDIT_PATIENT_FROM_DETAILS_DIALOG");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        if (executor != null) {
            executor.shutdown();
        }

        binding = null;
    }
}