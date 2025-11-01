package com.example.essycoff.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.essycoff.R;
import com.example.essycoff.databinding.FragmentProfileBinding;
import com.example.essycoff.utils.Prefs;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private Prefs prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        prefs = new Prefs(requireContext());

        String email = prefs.getUserId();
        if (email == null || email.isEmpty()) email = "kasir@gmail.com";
        binding.tvEmail.setText(email);

        binding.btnLogout.setOnClickListener(v -> {
            prefs.clear();
            android.content.Intent intent = new android.content.Intent(requireContext(), com.example.essycoff.ui.auth.LoginActivity.class);
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
