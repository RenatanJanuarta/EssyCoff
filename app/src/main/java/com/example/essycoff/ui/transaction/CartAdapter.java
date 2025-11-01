package com.example.essycoff.ui.transaction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.essycoff.R;
import com.example.essycoff.data.model.CartItem;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {

    public interface Listener {
        void onPlus(int position);
        void onMinus(int position);
        void onRemove(int position);
    }

    private final List<CartItem> items;
    private final Listener listener;

    public CartAdapter(List<CartItem> items, Listener l) {
        this.items = items;
        this.listener = l;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        CartItem ci = items.get(position);
        h.tvName.setText(ci.product.name);
        h.tvQty.setText(String.valueOf(ci.qty));
        h.tvLineTotal.setText(NumberFormat.getCurrencyInstance(new Locale("in", "ID")).format(ci.lineTotal()));
        h.btnPlus.setOnClickListener(v -> { if (listener != null) listener.onPlus(h.getBindingAdapterPosition()); });
        h.btnMinus.setOnClickListener(v -> { if (listener != null) listener.onMinus(h.getBindingAdapterPosition()); });
        h.btnRemove.setOnClickListener(v -> { if (listener != null) listener.onRemove(h.getBindingAdapterPosition()); });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvQty, tvLineTotal; Button btnPlus, btnMinus, btnRemove;
        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvQty = itemView.findViewById(R.id.tvQty);
            tvLineTotal = itemView.findViewById(R.id.tvLineTotal);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}
