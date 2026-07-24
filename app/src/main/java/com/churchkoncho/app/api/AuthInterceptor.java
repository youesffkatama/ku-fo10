package com.churchkoncho.app.api;

import android.content.Context;
import com.churchkoncho.app.data.PrefsManager;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import java.io.IOException;

public class AuthInterceptor implements Interceptor {
    private final Context context;

    public AuthInterceptor(Context context) {
        this.context = context;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request original = chain.request();

        Request.Builder builder = original.newBuilder()
                .header("Accept", "application/json");

        String token = PrefsManager.getToken(context);
        if (token != null && !token.isEmpty()) {
            builder.header("Authorization", "Bearer " + token);
        }

        if (original.body() != null && original.header("Content-Type") == null) {
            builder.header("Content-Type", "application/json");
        }

        return chain.proceed(builder.build());
    }
}
