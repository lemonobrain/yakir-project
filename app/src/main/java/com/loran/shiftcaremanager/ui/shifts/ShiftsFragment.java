package com.loran.shiftcaremanager.ui.shifts;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.loran.shiftcaremanager.adapter.ShiftTaskAdapter;
import com.loran.shiftcaremanager.dao.PatientDao;
import com.loran.shiftcaremanager.dao.ShiftTaskDao;
import com.loran.shiftcaremanager.database.AppDatabase;
import com.loran.shiftcaremanager.databinding.FragmentShiftsBinding;
import com.loran.shiftcaremanager.dialogs.AddShiftTaskDialog;
import com.loran.shiftcaremanager.dialogs.ConfirmDeleteDialog;
import com.loran.shiftcaremanager.model.Patient;
import com.loran.shiftcaremanager.model.ShiftTask;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ShiftsFragment extends Fragment {

    private FragmentShiftsBinding binding;
    private ShiftTaskAdapter adapter;
    private ShiftTaskDao shiftTaskDao;
    private PatientDao patientDao;
    private ExecutorService executor;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentShiftsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        executor = Executors.newSingleThreadExecutor();

        AppDatabase database = AppDatabase.getInstance(requireContext());
        shiftTaskDao = database.shiftTaskDao();
        patientDao = database.patientDao();

        setupRecyclerView();
        setupButtons();

        loadTasks();
    }

    private void setupRecyclerView() {
        adapter = new ShiftTaskAdapter();

        binding.recyclerViewShiftTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewShiftTasks.setAdapter(adapter);

        adapter.setOnTaskClickListener(task -> {
            showEditTaskDialog(task);
        });

        adapter.setOnTaskCheckedListener((task, isChecked) -> {
            task.setCompleted(isChecked);
            updateTask(task);
        });

        adapter.setOnTaskLongClickListener(task -> {
            showDeleteTaskConfirmation(task);
        });
    }

    private void setupButtons() {
        binding.btnAddShiftTask.setOnClickListener(v -> showAddTaskDialog());
    }

    private void showAddTaskDialog() {
        executor.execute(() -> {
            List<Patient> patients = patientDao.getAllPatients();

            requireActivity().runOnUiThread(() -> {
                AddShiftTaskDialog dialog = new AddShiftTaskDialog();
                dialog.setPatients(patients);

                dialog.setOnTaskSavedListener(task -> {
                    executor.execute(() -> {
                        shiftTaskDao.insertTask(task);

                        requireActivity().runOnUiThread(() -> {
                            Toast.makeText(requireContext(), "Task added", Toast.LENGTH_SHORT).show();
                            loadTasks();
                        });
                    });
                });

                dialog.show(getChildFragmentManager(), "ADD_TASK_DIALOG");
            });
        });
    }

    private void showEditTaskDialog(ShiftTask taskToEdit) {
        executor.execute(() -> {
            List<Patient> patients = patientDao.getAllPatients();

            requireActivity().runOnUiThread(() -> {
                AddShiftTaskDialog dialog = new AddShiftTaskDialog();
                dialog.setPatients(patients);
                dialog.setTaskToEdit(taskToEdit);

                dialog.setOnTaskSavedListener(updatedTask -> {
                    executor.execute(() -> {
                        shiftTaskDao.updateTask(updatedTask);

                        requireActivity().runOnUiThread(() -> {
                            Toast.makeText(requireContext(), "Task updated", Toast.LENGTH_SHORT).show();
                            loadTasks();
                        });
                    });
                });

                dialog.show(getChildFragmentManager(), "EDIT_TASK_DIALOG");
            });
        });
    }

    private void loadTasks() {
        executor.execute(() -> {
            List<ShiftTask> tasks = shiftTaskDao.getAllTasks();
            List<Patient> patients = patientDao.getAllPatients();

            Map<Integer, String> patientNameMap = new HashMap<>();

            for (Patient patient : patients) {
                patientNameMap.put(patient.getId(), patient.getFullName());
            }

            requireActivity().runOnUiThread(() -> {
                adapter.setPatientNameMap(patientNameMap);
                adapter.setTasks(tasks);
            });
        });
    }

    private void updateTask(ShiftTask task) {
        executor.execute(() -> {
            shiftTaskDao.updateTask(task);

            requireActivity().runOnUiThread(this::loadTasks);
        });
    }

    private void showDeleteTaskConfirmation(ShiftTask task) {
        ConfirmDeleteDialog dialog = new ConfirmDeleteDialog(
                "Delete Task",
                "Are you sure you want to delete this task?",
                () -> deleteTask(task)
        );

        dialog.show(getChildFragmentManager(), "DELETE_TASK_DIALOG");
    }

    private void deleteTask(ShiftTask task) {
        executor.execute(() -> {
            shiftTaskDao.deleteTask(task);

            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), "Task deleted", Toast.LENGTH_SHORT).show();
                loadTasks();
            });
        });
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