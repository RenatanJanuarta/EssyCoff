package com.example.essycoff.data.api;

import static com.example.essycoff.BuildConfig.SUPABASE_ANON_KEY;
import static com.example.essycoff.BuildConfig.SUPABASE_URL;

import android.content.Context;

import androidx.annotation.Nullable;

import com.example.essycoff.utils.Prefs;

import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static Retrofit restRetrofit;
    private static Retrofit authRetrofit;

    public static Retrofit get(Context context) {
        if (restRetrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(new SupabaseHeaderInterceptor(context))
                    .addInterceptor(logging)
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();

            restRetrofit = new Retrofit.Builder()
                    .baseUrl(SUPABASE_URL + "/rest/v1/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return restRetrofit;
    }

    public static Retrofit getAuth(Context context) {
        if (authRetrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(new SupabaseHeaderInterceptor(context))
                    .addInterceptor(logging)
                    .build();

            authRetrofit = new Retrofit.Builder()
                    .baseUrl(SUPABASE_URL + "/auth/v1/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return authRetrofit;
    }

    private static class SupabaseHeaderInterceptor implements Interceptor {
        private final Prefs prefs;
        SupabaseHeaderInterceptor(Context ctx) { this.prefs = new Prefs(ctx.getApplicationContext()); }
        @Override
        public Response intercept(Chain chain) throws java.io.IOException {
            Request original = chain.request();
            String token = prefs.getAccessToken();
            String auth = token != null ? ("Bearer " + token) : ("Bearer " + SUPABASE_ANON_KEY);
            Request request = original.newBuilder()
                    .header("apikey", SUPABASE_ANON_KEY)
                    .header("Authorization", auth)
                    .build();
            return chain.proceed(request);
        }
    }
}
