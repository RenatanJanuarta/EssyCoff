package com.example.essycoff.data.repository;

import android.content.Context;

import com.example.essycoff.data.api.ApiClient;
import com.example.essycoff.data.api.SupabaseService;
import com.example.essycoff.data.model.Product;

import java.util.List;

import retrofit2.Call;

public class ProductRepository {
    private final SupabaseService service;

    public ProductRepository(Context ctx) {
        service = ApiClient.get(ctx).create(SupabaseService.class);
    }

    public Call<List<Product>> getProducts(String query) {
        String orExpr = null;
        if (query != null) query = query.trim();
        if (query != null && !query.isEmpty()) {
            String term = query.replace(",", " ");
            orExpr = "(name.ilike.*" + term + "*,category.ilike.*" + term + "*)";
        }
        return service.getProducts("*", orExpr, "created_at.desc", 1000);
    }

    public Call<List<Product>> insert(Product p) {
        return service.insertProduct(p);
    }
}
