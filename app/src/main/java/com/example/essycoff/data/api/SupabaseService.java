package com.example.essycoff.data.api;

import com.example.essycoff.data.model.Order;
import com.example.essycoff.data.model.OrderItem;
import com.example.essycoff.data.model.Product;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

public interface SupabaseService {

    // PRODUCTS CRUD
    @GET("products")
    Call<List<Product>> getProducts(@Query("select") String select,
                                    @Query("or") String orExpr, // e.g. (name.ilike.*term*,category.ilike.*term*)
                                    @Query("order") String order,
                                    @Query("limit") Integer limit);

    @Headers({"Prefer: return=representation"})
    @POST("products")
    Call<List<Product>> insertProduct(@Body Product product);

    @Headers({"Prefer: return=representation"})
    @PATCH("products")
    Call<List<Product>> updateProduct(@Query("id") String idEq, @Body Map<String, Object> fields); // idEq: eq.<uuid>

    @DELETE("products")
    Call<Void> deleteProduct(@Query("id") String idEq); // idEq: eq.<uuid>

    // ORDERS
    @Headers({"Prefer: return=representation"})
    @POST("orders")
    Call<List<Order>> insertOrder(@Body Order order);

    // ORDER ITEMS
    @Headers({"Prefer: return=representation"})
    @POST("order_items")
    Call<List<OrderItem>> insertOrderItems(@Body List<OrderItem> items);

    // HISTORY
    @GET("orders")
    Call<List<Order>> getOrders(@QueryMap Map<String, String> filters);
}
