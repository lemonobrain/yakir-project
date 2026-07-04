package com.loran.shiftcaremanager.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.loran.shiftcaremanager.R;
import com.loran.shiftcaremanager.databinding.FragmentProfileBinding;
import com.loran.shiftcaremanager.model.UserProfile;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        loadUserInfo();

        binding.btnLogout.setOnClickListener(v -> logoutUser());
    }

    private void loadUserInfo() {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            goToLogin();
            return;
        }

        String uid = currentUser.getUid();

        firestore.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (binding == null) {
                        return;
                    }

                    if (documentSnapshot.exists()) {
                        UserProfile profile = documentSnapshot.toObject(UserProfile.class);

                        if (profile != null) {
                            binding.tvStaffName.setText("Name: " + profile.getFullName());
                            binding.tvStaffEmail.setText("Email: " + profile.getEmail());
                            binding.tvStaffRole.setText("Role: " + profile.getRole());
                        }
                    } else {
                        binding.tvStaffName.setText("Name: Staff User");
                        binding.tvStaffEmail.setText("Email: " + currentUser.getEmail());
                        binding.tvStaffRole.setText("Role: Shift Manager");
                    }
                })
                .addOnFailureListener(e -> {
                    if (binding == null) {
                        return;
                    }

                    binding.tvStaffName.setText("Name: Staff User");
                    binding.tvStaffEmail.setText("Email: " + currentUser.getEmail());
                    binding.tvStaffRole.setText("Role: Shift Manager");

                    Toast.makeText(requireContext(), "Could not load profile", Toast.LENGTH_SHORT).show();
                });
    }

    private void logoutUser() {
        firebaseAuth.signOut();

        Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show();

        goToLogin();
    }

    private void goToLogin() {
        NavOptions navOptions = new NavOptions.Builder()
                .setPopUpTo(R.id.nav_graph, true)
                .build();

        NavHostFragment.findNavController(this)
                .navigate(R.id.loginFragment, null, navOptions);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}