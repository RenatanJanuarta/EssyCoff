package com.example.essycoff.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String NAME = "essycoff_prefs";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_USER_ID = "user_id";

    private final SharedPreferences sp;

    public Prefs(Context ctx) {
        sp = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public void setAccessToken(String token) {
        sp.edit().putString(KEY_ACCESS_TOKEN, token).apply();
    }

    public String getAccessToken() {
        return sp.getString(KEY_ACCESS_TOKEN, null);
    }

    public void setUserId(String userId) {
        sp.edit().putString(KEY_USER_ID, userId).apply();
    }

    public String getUserId() {
        return sp.getString(KEY_USER_ID, null);
    }

    public void clear() {
        sp.edit().clear().apply();
    }
}
