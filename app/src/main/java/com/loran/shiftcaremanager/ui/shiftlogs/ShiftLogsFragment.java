package com.loran.shiftcaremanager.ui.shiftlogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.loran.shiftcaremanager.adapter.ShiftLogAdapter;
import com.loran.shiftcaremanager.dao.ShiftLogDao;
import com.loran.shiftcaremanager.database.AppDatabase;
import com.loran.shiftcaremanager.databinding.FragmentShiftLogsBinding;
import com.loran.shiftcaremanager.dialogs.AddShiftLogDialog;
import com.loran.shiftcaremanager.dialogs.ConfirmDeleteDialog;
import com.loran.shiftcaremanager.model.ShiftLog;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ShiftLogsFragment extends Fragment {

    private FragmentShiftLogsBinding binding;
    private ShiftLogAdapter adapter;
    private ShiftLogDao shiftLogDao;
    private ExecutorService executor;
    private FirebaseAuth firebaseAuth;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentShiftLogsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        executor = Executors.newSingleThreadExecutor();
        firebaseAuth = FirebaseAuth.getInstance();

        AppDatabase database = AppDatabase.getInstance(requireContext());
        shiftLogDao = database.shiftLogDao();

        setupRecyclerView();
        setupButtons();

        loadShiftLogs();
    }

    private void setupRecyclerView() {
        adapter = new ShiftLogAdapter();

        binding.recyclerViewShiftLogs.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewShiftLogs.setAdapter(adapter);

        adapter.setOnShiftLogClickListener(shiftLog -> {
            showEditShiftLogDialog(shiftLog);
        });

        adapter.setOnShiftLogLongClickListener(shiftLog -> {
            showDeleteShiftLogConfirmation(shiftLog);
        });
    }

    private void setupButtons() {
        binding.btnAddShiftLog.setOnClickListener(v -> showAddShiftLogDialog());
    }

    private void showAddShiftLogDialog() {
        AddShiftLogDialog dialog = new AddShiftLogDialog();

        dialog.setOnShiftLogSavedListener(shiftLog -> {
            FirebaseUser user = firebaseAuth.getCurrentUser();

            if (user != null) {
                shiftLog.setStaffUid(user.getUid());
                shiftLog.setStaffEmail(user.getEmail());
            }

            executor.execute(() -> {
                shiftLogDao.insertShiftLog(shiftLog);

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Shift added", Toast.LENGTH_SHORT).show();
                    loadShiftLogs();
                });
            });
        });

        dialog.show(getChildFragmentManager(), "ADD_SHIFT_LOG_DIALOG");
    }

    private void showEditShiftLogDialog(ShiftLog shiftLogToEdit) {
        AddShiftLogDialog dialog = new AddShiftLogDialog();
        dialog.setShiftLogToEdit(shiftLogToEdit);

        dialog.setOnShiftLogSavedListener(updatedShiftLog -> {
            executor.execute(() -> {
                shiftLogDao.updateShiftLog(updatedShiftLog);

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Shift updated", Toast.LENGTH_SHORT).show();
                    loadShiftLogs();
                });
            });
        });

        dialog.show(getChildFragmentManager(), "EDIT_SHIFT_LOG_DIALOG");
    }

    private void showDeleteShiftLogConfirmation(ShiftLog shiftLog) {
        ConfirmDeleteDialog dialog = new ConfirmDeleteDialog(
                "Delete Shift",
                "Are you sure you want to delete this shift?",
                () -> deleteShiftLog(shiftLog)
        );

        dialog.show(getChildFragmentManager(), "DELETE_SHIFT_LOG_DIALOG");
    }

    private void deleteShiftLog(ShiftLog shiftLog) {
        executor.execute(() -> {
            shiftLogDao.deleteShiftLog(shiftLog);

            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), "Shift deleted", Toast.LENGTH_SHORT).show();
                loadShiftLogs();
            });
        });
    }

    private void loadShiftLogs() {
        executor.execute(() -> {
            List<ShiftLog> shiftLogs = shiftLogDao.getAllShiftLogs();

            requireActivity().runOnUiThread(() -> {
                if (binding == null) {
                    return;
                }

                adapter.setShiftLogs(shiftLogs);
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