package com.example.essycoff.ui.menu;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.essycoff.R;
import com.example.essycoff.data.model.Product;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.VH> {

    public interface OnItemAction {
        void onAdd(Product p);
    }

    private final List<Product> items = new ArrayList<>();
    private final OnItemAction listener;

    public ProductAdapter(OnItemAction l) {
        this.listener = l;
    }

    public void submit(List<Product> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Product p = items.get(position);
        h.tvName.setText(p.name);
        // Use Locale.getDefault() instead of the deprecated constructor
        Locale locale = new Locale("in", "ID");
        h.tvPrice.setText(NumberFormat.getCurrencyInstance(locale).format(p.price));
        h.tvStock.setText("Stok: " + p.stock);
        
        // Get the image URL using the helper method
        String imageUrl = p.getImageUrl();
        
        // Load image with Glide
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(h.ivImage.getContext())
                .load(imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)  // Using system gallery icon as placeholder
                .error(android.R.drawable.ic_dialog_alert)       // Using system alert icon for errors
                .centerCrop()
                .into(h.ivImage);
        } else {
            // If no image URL is available, show a placeholder
            h.ivImage.setImageResource(android.R.color.darker_gray);
        }
        
        h.btnAdd.setOnClickListener(v -> {
            if (listener != null) listener.onAdd(p);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivImage; TextView tvName; TextView tvPrice; TextView tvStock; Button btnAdd;
        VH(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivImage);
            tvName = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvStock = itemView.findViewById(R.id.tvStock);
            btnAdd = itemView.findViewById(R.id.btnAdd);
        }
    }
}

