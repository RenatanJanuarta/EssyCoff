package com.example.essycoff.data.model;

public class CartItem {
    public Product product;
    public int qty;

    public CartItem(Product p, int q) {
        this.product = p;
        this.qty = q;
    }

    public double lineTotal() {
        return product.price * qty;
    }
}
