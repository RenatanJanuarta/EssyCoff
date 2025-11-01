package com.example.essycoff.ui.products;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.database.Cursor;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.essycoff.databinding.FragmentProductsBinding;
import com.example.essycoff.data.model.Product;
import com.example.essycoff.data.repository.ProductRepository;

public class ProductsFragment extends Fragment {

    private FragmentProductsBinding binding;
    private Uri selectedImageUri;
    private ProductRepository repository;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    binding.ivPreview.setImageURI(selectedImageUri);
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProductsBinding.inflate(inflater, container, false);
        repository = new ProductRepository(requireContext());

        binding.btnPickImage.setOnClickListener(v -> openImagePicker());
        binding.btnSaveProduct.setOnClickListener(v -> saveProduct());

        return binding.getRoot();
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (getContext() == null) return null;
        if ("content".equals(uri.getScheme())) {
            try (Cursor cursor = getContext().getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex >= 0) result = cursor.getString(nameIndex);
                }
            }
        }
        if (result == null) {
            result = uri.getLastPathSegment();
        }
        return result;
    }

    private void saveProduct() {
        String name = binding.etName.getText().toString().trim();
        String priceStr = binding.etPrice.getText().toString().trim();
        String stockStr = binding.etStock.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
            android.widget.Toast.makeText(requireContext(), "Nama, harga, dan stok wajib", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        double price;
        int stock;
        try {
            price = Double.parseDouble(priceStr);
            stock = Integer.parseInt(stockStr);
        } catch (Exception e) {
            android.widget.Toast.makeText(requireContext(), "Format harga/stok salah", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }

        Product p = new Product();
        p.name = name;
        p.price = price;
        p.stock = stock;
        // Belum upload ke Storage; jika ada gambar, untuk sementara tidak diset (null)
        // Alternatif: isi image_url dengan URI lokal agar tetap terlihat di UI via Glide, tapi DB butuh URL publik.
        if (selectedImageUri != null) {
            p.image_url = selectedImageUri.toString(); // catatan: ini bukan URL publik Supabase Storage.
        }

        repository.insert(p).enqueue(new retrofit2.Callback<java.util.List<Product>>() {
            @Override
            public void onResponse(@NonNull retrofit2.Call<java.util.List<Product>> call, @NonNull retrofit2.Response<java.util.List<Product>> response) {
                if (response.isSuccessful()) {
                    android.widget.Toast.makeText(requireContext(), "Produk disimpan", android.widget.Toast.LENGTH_SHORT).show();
                    binding.etName.setText("");
                    binding.etPrice.setText("");
                    binding.etStock.setText("");
                    binding.etCategory.setText("");
                    selectedImageUri = null;
                    binding.ivPreview.setImageDrawable(null);
                } else {
                    android.widget.Toast.makeText(requireContext(), "Gagal simpan: " + response.code(), android.widget.Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull retrofit2.Call<java.util.List<Product>> call, @NonNull Throwable t) {
                android.widget.Toast.makeText(requireContext(), t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
