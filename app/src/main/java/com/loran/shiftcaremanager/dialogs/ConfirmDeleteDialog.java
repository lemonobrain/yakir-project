package com.loran.shiftcaremanager.dialogs;

import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ConfirmDeleteDialog extends DialogFragment {

    private String title;
    private String message;
    private OnConfirmDeleteListener listener;

    public interface OnConfirmDeleteListener {
        void onConfirmDelete();
    }

    public ConfirmDeleteDialog(String title, String message, OnConfirmDeleteListener listener) {
        this.title = title;
        this.message = message;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        return new MaterialAlertDialogBuilder(requireActivity())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (listener != null) {
                        listener.onConfirmDelete();
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();
    }
}