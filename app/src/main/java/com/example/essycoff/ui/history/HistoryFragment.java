package com.example.essycoff.ui.history;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.essycoff.databinding.FragmentHistoryBinding;
import com.example.essycoff.data.model.Order;
import com.example.essycoff.data.repository.OrderRepository;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistoryFragment extends Fragment {

    private FragmentHistoryBinding binding;
    private HistoryAdapter adapter;
    private OrderRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHistoryBinding.inflate(inflater, container, false);
        adapter = new HistoryAdapter();
        repository = new OrderRepository(requireContext());

        binding.rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvHistory.setAdapter(adapter);

        // Setup search
        binding.etFilter.addTextChangedListener(new android.text.TextWatcher() {
            private android.os.Handler handler = new android.os.Handler();
            private Runnable workRunnable;

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Remove any pending callbacks
                if (workRunnable != null) {
                    handler.removeCallbacks(workRunnable);
                }
                
                // Create new runnable to execute after delay
                workRunnable = () -> loadOrders(s.toString());
                
                // Post delayed to avoid too many API calls while typing
                handler.postDelayed(workRunnable, 500); // 500ms delay
            }
            
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        loadOrders("");
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void loadOrders(String query) {
        String searchQuery = null;
        if (query != null && !query.trim().isEmpty()) {
            searchQuery = query.trim().replace(" ", "*");
        }
        
        repository.getOrders("created_at.desc", 200, searchQuery).enqueue(new Callback<List<Order>>() {
            @Override
            public void onResponse(@NonNull Call<List<Order>> call, @NonNull Response<List<Order>> response) {
                if (!isAdded()) return;
                if (response.isSuccessful()) {
                    adapter.submit(response.body());
                } else {
                    adapter.submit(java.util.Collections.emptyList());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Order>> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                adapter.submit(java.util.Collections.emptyList());
            }
        });
    }
}
