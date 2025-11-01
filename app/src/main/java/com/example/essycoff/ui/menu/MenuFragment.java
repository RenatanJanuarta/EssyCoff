package com.example.essycoff.ui.menu;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.essycoff.databinding.FragmentMenuBinding;
import com.example.essycoff.data.model.Product;
import com.example.essycoff.data.repository.ProductRepository;
import com.example.essycoff.utils.CartManager;
import com.example.essycoff.utils.GridSpacingItemDecoration;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MenuFragment extends Fragment {

    private FragmentMenuBinding binding;
    private ProductRepository repository;
    private ProductAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMenuBinding.inflate(inflater, container, false);
        repository = new ProductRepository(requireContext());
        adapter = new ProductAdapter(p -> {
            CartManager.get().add(p);
            // Optional: snackbar/toast bisa ditambahkan
        });

        binding.rvMenu.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvMenu.setHasFixedSize(true);
        int spacing = (int) (12 * getResources().getDisplayMetrics().density);
        binding.rvMenu.addItemDecoration(new GridSpacingItemDecoration(2, spacing, true));
        binding.rvMenu.setAdapter(adapter);

        binding.btnGoToCart.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(com.example.essycoff.R.id.transactionFragment)
        );

        binding.etSearch.addTextChangedListener(new android.text.TextWatcher() {
            private android.os.Handler handler = new android.os.Handler();
            private Runnable workRunnable;

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Remove any pending callbacks
                if (workRunnable != null) {
                    handler.removeCallbacks(workRunnable);
                }
                
                // Create new runnable to execute after delay
                workRunnable = () -> loadProducts(s.toString());
                
                // Post delayed to avoid too many API calls while typing
                handler.postDelayed(workRunnable, 500); // 500ms delay
            }
            
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        loadProducts(null);
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void loadProducts(@Nullable String q) {
        repository.getProducts(q).enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(@NonNull Call<List<Product>> call, @NonNull Response<List<Product>> response) {
                if (isAdded()) {
                    if (response.isSuccessful()) {
                        adapter.submit(response.body());
                    } else {
                        adapter.submit(java.util.Collections.emptyList());
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Product>> call, @NonNull Throwable t) {
                if (isAdded()) adapter.submit(java.util.Collections.emptyList());
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) {
            String q = String.valueOf(binding.etSearch.getText());
            if (q.isEmpty()) q = null;
            loadProducts(q);
        }
    }
}
