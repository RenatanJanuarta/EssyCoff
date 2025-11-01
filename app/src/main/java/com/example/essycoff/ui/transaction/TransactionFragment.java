package com.example.essycoff.ui.transaction;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.navigation.Navigation;

import com.example.essycoff.databinding.FragmentTransactionBinding;
import com.example.essycoff.utils.CartManager;
import com.example.essycoff.data.model.CartItem;
import com.example.essycoff.data.model.Order;
import com.example.essycoff.data.model.OrderItem;
import com.example.essycoff.data.repository.OrderRepository;
import com.example.essycoff.utils.Prefs;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Date;

public class TransactionFragment extends Fragment {

    private FragmentTransactionBinding binding;
    private CartAdapter adapter;
    private OrderRepository orderRepository;
    private Prefs prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTransactionBinding.inflate(inflater, container, false);
        orderRepository = new OrderRepository(requireContext());
        prefs = new Prefs(requireContext());

        List<CartItem> items = CartManager.get().getItems();
        adapter = new CartAdapter(items, new CartAdapter.Listener() {
            @Override public void onPlus(int position) { items.get(position).qty++; refreshTotals(); adapter.notifyItemChanged(position); }
            @Override public void onMinus(int position) {
                if (items.get(position).qty > 1) { items.get(position).qty--; adapter.notifyItemChanged(position); }
                else { items.remove(position); adapter.notifyItemRemoved(position); }
                refreshTotals();
            }
            @Override public void onRemove(int position) { items.remove(position); adapter.notifyItemRemoved(position); refreshTotals(); }
        });

        binding.rvCart.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCart.setAdapter(adapter);

        binding.etCash.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { computeChange(); }
            @Override public void afterTextChanged(android.text.Editable s) { computeChange(); }
        });

        binding.btnPay.setOnClickListener(v -> saveTransaction(v));

        refreshTotals();
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void refreshTotals() {
        double subtotal = CartManager.get().subtotal();
        binding.tvSubtotal.setText("Subtotal: " + NumberFormat.getCurrencyInstance(new Locale("in","ID")).format(subtotal));
        computeChange();
    }

    private void computeChange() {
        double subtotal = CartManager.get().subtotal();
        double cash = 0;
        try { cash = Double.parseDouble(String.valueOf(binding.etCash.getText())); } catch (Exception ignored) {}
        double change = Math.max(0, cash - subtotal);
        binding.tvChange.setText("Kembalian: " + NumberFormat.getCurrencyInstance(new Locale("in","ID")).format(change));
    }

    private String generateOrderNumber() {
        String date = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        // Sederhana: gunakan timestamp tail sebagai urutan
        String seq = String.valueOf(System.currentTimeMillis()).substring(8);
        return "ESC-" + date + "-" + seq;
    }

    private void saveTransaction(View v) {
        List<CartItem> items = CartManager.get().getItems();
        if (items.isEmpty()) {
            android.widget.Toast.makeText(requireContext(), "Keranjang kosong", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        double subtotal = CartManager.get().subtotal();
        double cash = 0; try { cash = Double.parseDouble(String.valueOf(binding.etCash.getText())); } catch (Exception ignored) {}
        double change = Math.max(0, cash - subtotal);
        String customer = String.valueOf(binding.etCustomer.getText());

        Order order = new Order();
        order.order_number = generateOrderNumber();
        order.customer_name = customer.isEmpty() ? null : customer;
        order.subtotal = subtotal;
        order.cash = cash;
        order.change = change;
        order.user_id = prefs.getUserId();

        // 1) insert order
        orderRepository.insertOrder(order).enqueue(new retrofit2.Callback<java.util.List<Order>>() {
            @Override
            public void onResponse(@NonNull retrofit2.Call<java.util.List<Order>> call, @NonNull retrofit2.Response<java.util.List<Order>> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Order saved = response.body().get(0);
                    // 2) build order_items and insert
                    List<OrderItem> toInsert = new ArrayList<>();
                    for (CartItem ci : items) {
                        OrderItem oi = new OrderItem();
                        oi.order_id = saved.id;
                        oi.product_id = ci.product.id;
                        oi.qty = ci.qty;
                        oi.price = ci.product.price;
                        toInsert.add(oi);
                    }
                    orderRepository.insertOrderItems(toInsert).enqueue(new retrofit2.Callback<java.util.List<OrderItem>>() {
                        @Override
                        public void onResponse(@NonNull retrofit2.Call<java.util.List<OrderItem>> call2, @NonNull retrofit2.Response<java.util.List<OrderItem>> resp2) {
                            if (!isAdded()) return;
                            if (resp2.isSuccessful()) {
                                CartManager.get().clear();
                                adapter.notifyDataSetChanged();
                                refreshTotals();
                                android.widget.Toast.makeText(requireContext(), "Transaksi disimpan", android.widget.Toast.LENGTH_SHORT).show();
                                // 3) navigate ke History
                                Navigation.findNavController(v).navigate(com.example.essycoff.R.id.historyFragment);
                            } else {
                                android.widget.Toast.makeText(requireContext(), "Gagal simpan items: " + resp2.code(), android.widget.Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(@NonNull retrofit2.Call<java.util.List<OrderItem>> call2, @NonNull Throwable t2) {
                            if (!isAdded()) return;
                            android.widget.Toast.makeText(requireContext(), t2.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    android.widget.Toast.makeText(requireContext(), "Gagal simpan order: " + response.code(), android.widget.Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull retrofit2.Call<java.util.List<Order>> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                android.widget.Toast.makeText(requireContext(), t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }
}
