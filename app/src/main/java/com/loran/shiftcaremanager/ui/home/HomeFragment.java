package com.loran.shiftcaremanager.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.loran.shiftcaremanager.dao.PatientDao;
import com.loran.shiftcaremanager.dao.ShiftTaskDao;
import com.loran.shiftcaremanager.database.AppDatabase;
import com.loran.shiftcaremanager.databinding.FragmentHomeBinding;

import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private PatientDao patientDao;
    private ShiftTaskDao shiftTaskDao;
    private ExecutorService executor;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        executor = Executors.newSingleThreadExecutor();

        AppDatabase database = AppDatabase.getInstance(requireContext());
        patientDao = database.patientDao();
        shiftTaskDao = database.shiftTaskDao();

        loadDashboardData();
    }

    @Override
    public void onResume() {
        super.onResume();

        if (binding != null && patientDao != null && shiftTaskDao != null) {
            loadDashboardData();
        }
    }

    private void loadDashboardData() {
        executor.execute(() -> {
            int patientsCount = patientDao.countPatients();
            int openTasksCount = shiftTaskDao.countOpenTasks();
            int completedTasksCount = shiftTaskDao.countCompletedTasks();
            String currentShift = getCurrentShift();

            requireActivity().runOnUiThread(() -> {
                if (binding == null) {
                    return;
                }

                binding.tvCurrentShift.setText("Current shift: " + currentShift);
                binding.tvPatientsCount.setText("Patients: " + patientsCount);
                binding.tvOpenTasksCount.setText("Open tasks: " + openTasksCount);
                binding.tvCompletedTasksCount.setText("Completed tasks: " + completedTasksCount);
            });
        });
    }

    private String getCurrentShift() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);

        if (hour >= 6 && hour < 14) {
            return "Morning";
        } else if (hour >= 14 && hour < 22) {
            return "Evening";
        } else {
            return "Night";
        }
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