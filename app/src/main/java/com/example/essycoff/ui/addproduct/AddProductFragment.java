package com.example.essycoff.ui.addproduct;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.essycoff.R;
import com.example.essycoff.data.model.Product;
import com.example.essycoff.data.repository.ProductRepository;
import com.example.essycoff.databinding.FragmentAddProductBinding;

import java.io.File;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddProductFragment extends Fragment {
    private FragmentAddProductBinding binding;
    private Uri selectedImageUri;
    private final ActivityResultLauncher<Intent> pickImage = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    Glide.with(this)
                            .load(selectedImageUri)
                            .centerCrop()
                            .into(binding.ivProductImage);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAddProductBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Set up image picker click listener on the FAB
        binding.fabAddImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            pickImage.launch(intent);
        });

        // Also make the image itself clickable
        binding.ivProductImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            pickImage.launch(intent);
        });

        binding.btnSave.setOnClickListener(v -> addProduct());
    }

    private void addProduct() {
        // Get references to the input fields
        String name = binding.tilProductName.getEditText().getText().toString().trim();
        String priceStr = binding.tilProductPrice.getEditText().getText().toString().trim();
        String stockStr = binding.tilProductStock.getEditText().getText().toString().trim();
        String description = binding.tilProductDescription.getEditText().getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
            Toast.makeText(requireContext(), "Harap isi semua field", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedImageUri == null) {
            Toast.makeText(requireContext(), "Pilih gambar produk terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int price = Integer.parseInt(priceStr);
            int stock = Integer.parseInt(stockStr);

            // Create product object with public fields
            Product product = new Product();
            product.name = name;
            product.price = price;
            product.stock = stock;
            product.image_url = ""; // You'll need to upload the image first and get the URL
            
            // Show loading
            binding.progressBar.setVisibility(View.VISIBLE);
            binding.btnSave.setEnabled(false);
            binding.btnSave.setText("Menyimpan...");

            // Insert product
            ProductRepository repository = new ProductRepository(requireContext());
            Call<List<Product>> call = repository.insert(product);
            call.enqueue(new Callback<List<Product>>() {
                @Override
                public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnSave.setEnabled(true);
                    binding.btnSave.setText("Simpan Produk");
                    
                    if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                        // Handle image upload here if needed
                        // You'll need to implement a separate method to upload the image
                        // and update the product with the image URL
                        
                        Toast.makeText(requireContext(), "Produk berhasil ditambahkan", Toast.LENGTH_SHORT).show();
                        requireActivity().onBackPressed();
                    } else {
                        Toast.makeText(requireContext(), "Gagal menambahkan produk", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<List<Product>> call, Throwable t) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnSave.setEnabled(true);
                    binding.btnSave.setText("Simpan Produk");
                    Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Harga dan stok harus berupa angka", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
