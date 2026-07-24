package com.churchkoncho.app;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.churchkoncho.app.data.PrefsManager;

public class SplashActivity extends AppCompatActivity {
    private boolean navigated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!isFinishing() && !navigated) {
                navigated = true;
                Intent intent;
                if (PrefsManager.isLoggedIn(SplashActivity.this)) {
                    intent = new Intent(SplashActivity.this, HubActivity.class);
                } else {
                    intent = new Intent(SplashActivity.this, LoginActivity.class);
                }
                startActivity(intent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_in);
                finish();
            }
        }, 2000);
    }

    @Override
    protected void onDestroy() {
        navigated = true;
        super.onDestroy();
    }
}
