package com.example.essycoff.data.model.auth;

public class AuthResponse {
    public String access_token;
    public String token_type;
    public int expires_in;
    public String refresh_token;
    public AuthUser user;

    public static class AuthUser {
        public String id;
        public String email;
    }
}
