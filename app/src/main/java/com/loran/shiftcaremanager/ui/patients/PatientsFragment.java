package com.loran.shiftcaremanager.ui.patients;

import android.os.Bundle;
import androidx.navigation.fragment.NavHostFragment;
import com.loran.shiftcaremanager.R;
import com.loran.shiftcaremanager.dialogs.ConfirmDeleteDialog;
import com.loran.shiftcaremanager.dialogs.AddPatientDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.loran.shiftcaremanager.adapter.PatientAdapter;
import com.loran.shiftcaremanager.dao.PatientDao;
import com.loran.shiftcaremanager.database.AppDatabase;
import com.loran.shiftcaremanager.databinding.FragmentPatientsBinding;
import com.loran.shiftcaremanager.model.Patient;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PatientsFragment extends Fragment {

    private FragmentPatientsBinding binding;
    private PatientAdapter adapter;
    private PatientDao patientDao;
    private ExecutorService executor;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentPatientsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        executor = Executors.newSingleThreadExecutor();

        AppDatabase database = AppDatabase.getInstance(requireContext());
        patientDao = database.patientDao();

        setupRecyclerView();
        setupButtons();
        setupSearch();

        loadPatients();
    }

    private void setupRecyclerView() {
        adapter = new PatientAdapter();

        binding.recyclerViewPatients.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewPatients.setAdapter(adapter);

        adapter.setOnPatientClickListener(patient -> {
            Bundle bundle = new Bundle();
            bundle.putInt("patientId", patient.getId());

            NavHostFragment.findNavController(this)
                    .navigate(R.id.patientDetailsFragment, bundle);
        });

        adapter.setOnPatientLongClickListener(patient -> {
            showDeletePatientConfirmation(patient);
        });
    }

    private void setupButtons() {
        binding.btnAddPatient.setOnClickListener(v -> showAddPatientDialog());
    }

    private void showAddPatientDialog() {
        AddPatientDialog dialog = new AddPatientDialog();

        dialog.setOnPatientSavedListener(patient -> {
            executor.execute(() -> {
                patientDao.insertPatient(patient);

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Patient added", Toast.LENGTH_SHORT).show();
                    loadPatients();
                });
            });
        });

        dialog.show(getChildFragmentManager(), "ADD_PATIENT_DIALOG");
    }

    private void showEditPatientDialog(Patient patientToEdit) {
        AddPatientDialog dialog = new AddPatientDialog();
        dialog.setPatientToEdit(patientToEdit);

        dialog.setOnPatientSavedListener(updatedPatient -> {
            executor.execute(() -> {
                patientDao.updatePatient(updatedPatient);

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Patient updated", Toast.LENGTH_SHORT).show();
                    loadPatients();
                });
            });
        });

        dialog.show(getChildFragmentManager(), "EDIT_PATIENT_DIALOG");
    }

    private void setupSearch() {
        binding.etSearchPatient.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchPatients(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Not needed
            }
        });
    }

    private void loadPatients() {
        executor.execute(() -> {
            List<Patient> patients = patientDao.getAllPatients();

            requireActivity().runOnUiThread(() -> {
                adapter.setPatients(patients);
            });
        });
    }

    private void searchPatients(String searchText) {
        executor.execute(() -> {
            List<Patient> results;

            if (searchText.trim().isEmpty()) {
                results = patientDao.getAllPatients();
            } else {
                results = patientDao.searchPatients(searchText);
            }

            requireActivity().runOnUiThread(() -> {
                adapter.setPatients(results);
            });
        });
    }

    private void addDemoPatient() {
        executor.execute(() -> {
            Patient patient = new Patient(
                    "Demo Patient",
                    "101",
                    35,
                    "Medium",
                    "Needs regular shift follow-up"
            );

            patientDao.insertPatient(patient);

            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), "Patient added", Toast.LENGTH_SHORT).show();
                loadPatients();
            });
        });
    }

    private void deletePatient(Patient patient) {
        executor.execute(() -> {
            patientDao.deletePatient(patient);

            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), "Patient deleted", Toast.LENGTH_SHORT).show();
                loadPatients();
            });
        });
    }

    private void showDeletePatientConfirmation(Patient patient) {
        ConfirmDeleteDialog dialog = new ConfirmDeleteDialog(
                "Delete Patient",
                "Are you sure you want to delete " + patient.getFullName() + "?",
                () -> deletePatient(patient)
        );

        dialog.show(getChildFragmentManager(), "DELETE_PATIENT_DIALOG");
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