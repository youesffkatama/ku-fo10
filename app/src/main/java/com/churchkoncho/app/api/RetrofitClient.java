package com.churchkoncho.app.api;

import android.content.Context;
import com.churchkoncho.app.BuildConfig;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

public class RetrofitClient {
    private static volatile Retrofit retrofit = null;
    private static volatile OkHttpClient okHttpClient = null;
    private static final String BASE_URL = BuildConfig.SERVER_URL + "/";

    private RetrofitClient() {}

    public static Retrofit getInstance(Context context) {
        if (retrofit == null) {
            synchronized (RetrofitClient.class) {
                if (retrofit == null) {
                    HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
                    logging.setLevel(HttpLoggingInterceptor.Level.BODY);

                    okHttpClient = new OkHttpClient.Builder()
                            .addInterceptor(new AuthInterceptor(context.getApplicationContext()))
                            .addInterceptor(new ErrorInterceptor(context.getApplicationContext()))
                            .addInterceptor(logging)
                            .connectTimeout(30, TimeUnit.SECONDS)
                            .readTimeout(90, TimeUnit.SECONDS)
                            .writeTimeout(30, TimeUnit.SECONDS)
                            .retryOnConnectionFailure(true)
                            .build();

                    retrofit = new Retrofit.Builder()
                            .baseUrl(BASE_URL)
                            .client(okHttpClient)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();
                }
            }
        }
        return retrofit;
    }

    public static ApiService getApi(Context context) {
        return getInstance(context).create(ApiService.class);
    }

    public static OkHttpClient getClient(Context context) {
        getInstance(context);
        return okHttpClient;
    }

    public static void reset() {
        synchronized (RetrofitClient.class) {
            retrofit = null;
            okHttpClient = null;
        }
    }
}
