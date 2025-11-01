package com.example.essycoff.data.model;

public class Product {
    public String id;
    public String name;
    public double price;
    public int stock;
    public String image_url;  // For Supabase compatibility
    public String imageUrl;   // For Java naming convention
    public String created_at;
    
    // Helper method to get the image URL regardless of which field is used
    public String getImageUrl() {
        if (image_url != null && !image_url.isEmpty()) {
            return image_url;
        }
        return imageUrl != null ? imageUrl : "";
    }
}
