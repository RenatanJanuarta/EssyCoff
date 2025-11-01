package com.example.essycoff.data.repository;

import android.content.Context;

import com.example.essycoff.data.api.ApiClient;
import com.example.essycoff.data.api.SupabaseService;
import com.example.essycoff.data.model.Order;
import com.example.essycoff.data.model.OrderItem;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;

public class OrderRepository {
    private final SupabaseService service;

    public OrderRepository(Context ctx) {
        service = ApiClient.get(ctx).create(SupabaseService.class);
    }

    public Call<List<Order>> insertOrder(Order order) {
        return service.insertOrder(order);
    }

    public Call<List<OrderItem>> insertOrderItems(List<OrderItem> items) {
        return service.insertOrderItems(items);
    }

    public Call<List<Order>> getOrders(String orderBy, Integer limit) {
        return getOrders(orderBy, limit, null);
    }

    public Call<List<Order>> getOrders(String orderBy, Integer limit, String searchQuery) {
        Map<String, String> map = new HashMap<>();
        if (orderBy != null) map.put("order", orderBy);
        if (limit != null) map.put("limit", String.valueOf(limit));
        if (searchQuery != null && !searchQuery.isEmpty()) {
            map.put("or", "(order_number.ilike.*" + searchQuery + "*,customer_name.ilike.*" + searchQuery + "*)");
        }
        map.put("select", "*");
        return service.getOrders(map);
    }
}
