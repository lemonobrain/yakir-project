package com.loran.shiftcaremanager.ui.login;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.loran.shiftcaremanager.R;
import com.loran.shiftcaremanager.databinding.FragmentLoginBinding;
import com.loran.shiftcaremanager.model.UserProfile;

public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        if (firebaseAuth.getCurrentUser() != null) {
            NavHostFragment.findNavController(this).navigate(R.id.homeFragment);
            return;
        }

        binding.btnLogin.setOnClickListener(v -> loginUser());
        binding.btnRegister.setOnClickListener(v -> registerUser());
    }

    private void loginUser() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (!validateLoginFields(email, password)) {
            return;
        }

        setButtonsEnabled(false);

        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    Toast.makeText(requireContext(), "Login successful", Toast.LENGTH_SHORT).show();
                    NavHostFragment.findNavController(this).navigate(R.id.homeFragment);
                })
                .addOnFailureListener(e -> {
                    setButtonsEnabled(true);
                    Toast.makeText(requireContext(), "Login failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void registerUser() {
        String fullName = binding.etFullName.getText().toString().trim();
        String role = binding.etRole.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (!validateRegisterFields(fullName, role, email, password)) {
            return;
        }

        setButtonsEnabled(false);

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();

                    UserProfile profile = new UserProfile(
                            uid,
                            email,
                            fullName,
                            role
                    );

                    firestore.collection("users")
                            .document(uid)
                            .set(profile)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(requireContext(), "Registration successful", Toast.LENGTH_SHORT).show();
                                NavHostFragment.findNavController(this).navigate(R.id.homeFragment);
                            })
                            .addOnFailureListener(e -> {
                                setButtonsEnabled(true);
                                Toast.makeText(requireContext(), "Profile save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {
                    setButtonsEnabled(true);
                    Toast.makeText(requireContext(), "Registration failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private boolean validateLoginFields(String email, String password) {
        if (TextUtils.isEmpty(email)) {
            binding.etEmail.setError("Email is required");
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            binding.etPassword.setError("Password is required");
            return false;
        }

        if (password.length() < 6) {
            binding.etPassword.setError("Password must be at least 6 characters");
            return false;
        }

        return true;
    }

    private boolean validateRegisterFields(String fullName, String role, String email, String password) {
        if (TextUtils.isEmpty(fullName)) {
            binding.etFullName.setError("Full name is required for registration");
            return false;
        }

        if (TextUtils.isEmpty(role)) {
            binding.etRole.setError("Role is required for registration");
            return false;
        }

        return validateLoginFields(email, password);
    }

    private void setButtonsEnabled(boolean enabled) {
        binding.btnLogin.setEnabled(enabled);
        binding.btnRegister.setEnabled(enabled);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}