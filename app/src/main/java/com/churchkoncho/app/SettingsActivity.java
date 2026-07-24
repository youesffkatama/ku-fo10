package com.churchkoncho.app;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.churchkoncho.app.api.RetrofitClient;
import com.churchkoncho.app.api.models.AuthResponse;
import com.churchkoncho.app.data.PrefsManager;
import com.churchkoncho.app.databinding.ActivitySettingsBinding;
import com.churchkoncho.app.util.NetworkUtils;
import com.churchkoncho.app.util.SessionUtils;
import java.util.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingsActivity extends AppCompatActivity {
    private ActivitySettingsBinding binding;
    private Call<AuthResponse> profileCall;
    private Call<AuthResponse> settingsCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ChurchKonchoApp.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.tvUsername.setText(PrefsManager.getUsername(this));
        binding.tvEmail.setText(PrefsManager.getEmail(this));

        restoreSettingsState();

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnSave.setOnClickListener(v -> saveSettings());
        binding.btnLogout.setOnClickListener(v -> SessionUtils.showLogoutDialog(this));

        loadProfile();
    }

    @Override
    protected void onDestroy() {
        if (profileCall != null) profileCall.cancel();
        if (settingsCall != null) settingsCall.cancel();
        super.onDestroy();
    }

    private void restoreSettingsState() {
        String theme = PrefsManager.getTheme(this);
        switch (theme) {
            case "dark": binding.rbDark.setChecked(true); break;
            case "light": binding.rbLight.setChecked(true); break;
            default: binding.rbSystem.setChecked(true); break;
        }

        String lang = PrefsManager.getLanguage(this);
        switch (lang) {
            case "ar": binding.rbArabic.setChecked(true); break;
            case "pt": binding.rbPortuguese.setChecked(true); break;
            default: binding.rbEnglish.setChecked(true); break;
        }
    }

    private void loadProfile() {
        if (!NetworkUtils.isOnline(this)) return;

        profileCall = RetrofitClient.getApi(this).getProfile();
        profileCall.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (isFinishing()) return;
                if (response.isSuccessful() && response.body() != null && response.body().getUser() != null) {
                    com.churchkoncho.app.api.models.User user = response.body().getUser();
                    binding.tvUsername.setText(user.getUsername());
                    binding.tvEmail.setText(user.getEmail());
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {}
        });
    }

    private void saveSettings() {
        String theme = "system";
        int themeId = binding.rgTheme.getCheckedRadioButtonId();
        if (themeId == R.id.rb_dark) theme = "dark";
        else if (themeId == R.id.rb_light) theme = "light";

        String lang = "en";
        int langId = binding.rgLanguage.getCheckedRadioButtonId();
        if (langId == R.id.rb_arabic) lang = "ar";
        else if (langId == R.id.rb_portuguese) lang = "pt";

        PrefsManager.setTheme(this, theme);
        PrefsManager.setLanguage(this, lang);

        binding.progressBar.setVisibility(View.VISIBLE);

        Map<String, Object> body = new HashMap<>();
        body.put("theme", theme);
        body.put("language", lang);

        settingsCall = RetrofitClient.getApi(this).updateSettings(body);
        settingsCall.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (isFinishing()) return;
                binding.progressBar.setVisibility(View.GONE);
                SessionUtils.showToast(SettingsActivity.this, getString(R.string.settings_saved));
                recreate();
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                if (isFinishing()) return;
                binding.progressBar.setVisibility(View.GONE);
                SessionUtils.showToast(SettingsActivity.this, getString(R.string.settings_saved_local));
                recreate();
            }
        });
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
