package com.example.essycoff.data.api;

import com.example.essycoff.data.model.auth.AuthRequest;
import com.example.essycoff.data.model.auth.AuthResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface AuthService {
    // POST /auth/v1/token?grant_type=password
    @Headers({"Content-Type: application/json"})
    @POST("token")
    Call<AuthResponse> login(@Query("grant_type") String grantType, @Body AuthRequest body);
}
