package com.example.essycoff.utils;

import com.example.essycoff.data.model.CartItem;
import com.example.essycoff.data.model.Product;

import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static CartManager INSTANCE;
    private final List<CartItem> items = new ArrayList<>();

    public static CartManager get() {
        if (INSTANCE == null) INSTANCE = new CartManager();
        return INSTANCE;
    }

    public List<CartItem> getItems() { return items; }

    public void clear() { items.clear(); }

    public void add(Product p) {
        for (CartItem ci : items) {
            if (ci.product.id != null && ci.product.id.equals(p.id)) {
                ci.qty += 1;
                return;
            }
        }
        items.add(new CartItem(p, 1));
    }

    public void remove(Product p) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).product.id.equals(p.id)) {
                items.remove(i);
                return;
            }
        }
    }

    public double subtotal() {
        double s = 0;
        for (CartItem ci : items) s += ci.lineTotal();
        return s;
    }
}
