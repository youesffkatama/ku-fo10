package com.churchkoncho.app.api;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.churchkoncho.app.data.PrefsManager;
import okhttp3.Interceptor;
import okhttp3.Response;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

public class ErrorInterceptor implements Interceptor {
    private final Context context;
    private static final AtomicBoolean handling401 = new AtomicBoolean(false);

    public ErrorInterceptor(Context context) {
        this.context = context;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Response response = chain.proceed(chain.request());

        if (response.code() == 401 && handling401.compareAndSet(false, true)) {
            PrefsManager.logout(context);
            new Handler(Looper.getMainLooper()).post(() -> {
                android.content.Intent intent = new android.content.Intent(context, com.churchkoncho.app.LoginActivity.class);
                intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
                context.startActivity(intent);
                handling401.set(false);
            });
        }

        return response;
    }
}
