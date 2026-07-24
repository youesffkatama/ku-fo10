package com.churchkoncho.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.churchkoncho.app.api.RetrofitClient;
import com.churchkoncho.app.api.models.AuthResponse;
import com.churchkoncho.app.data.PrefsManager;
import com.churchkoncho.app.databinding.ActivityHubBinding;
import com.facebook.shimmer.ShimmerFrameLayout;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HubActivity extends AppCompatActivity {
    private ActivityHubBinding binding;
    private Call<AuthResponse> profileCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ChurchKonchoApp.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityHubBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.shimmerLayout.getRoot().startShimmer();
        binding.mainContent.setVisibility(View.GONE);

        binding.btnSettings.setOnClickListener(v -> navigateTo(SettingsActivity.class));
        binding.btnHistory.setOnClickListener(v -> navigateTo(ChatHistoryActivity.class));

        binding.cardChat.setOnClickListener(v -> navigateTo(ChatActivity.class));
        binding.cardBible.setOnClickListener(v -> navigateTo(BibleActivity.class));
        binding.cardStory.setOnClickListener(v -> navigateTo(StoryActivity.class));
        binding.cardCoptic.setOnClickListener(v -> navigateTo(CopticActivity.class));

        binding.fabNewChat.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChatActivity.class);
            intent.putExtra("new_chat", true);
            navigateWithAnim(intent);
        });

        binding.swipeRefresh.setColorSchemeColors(
                ContextCompat.getColor(this, R.color.accent_gold));
        binding.swipeRefresh.setOnRefreshListener(() -> {
            loadProfile();
            binding.swipeRefresh.setRefreshing(false);
        });

        updateGreeting();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateGreeting();
        updateWelcome();
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadProfile();
    }

    @Override
    protected void onDestroy() {
        if (profileCall != null) profileCall.cancel();
        super.onDestroy();
    }

    private void updateGreeting() {
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        if (hour < 12) binding.tvGreeting.setText(R.string.good_morning);
        else if (hour < 17) binding.tvGreeting.setText(R.string.good_afternoon);
        else binding.tvGreeting.setText(R.string.good_evening);
    }

    private void updateWelcome() {
        binding.tvWelcome.setText(getString(R.string.welcome_user, PrefsManager.getUsername(this)));
    }

    private void loadProfile() {
        RetrofitClient.getApi(this).getProfile().enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (isFinishing()) return;
                if (response.isSuccessful() && response.body() != null && response.body().getUser() != null) {
                    AuthResponse res = response.body();
                    PrefsManager.saveAuth(HubActivity.this,
                            PrefsManager.getToken(HubActivity.this),
                            res.getUser().getId(),
                            res.getUser().getUsername(),
                            res.getUser().getEmail());
                    binding.tvWelcome.setText(getString(R.string.welcome_user, res.getUser().getUsername()));
                    if (res.getUser().getPersona() != null && res.getUser().getPersona().getName() != null) {
                        PrefsManager.setPersona(HubActivity.this, res.getUser().getPersona().getName());
                    }
                    if (res.getUser().getSettings() != null) {
                        if (res.getUser().getSettings().getTheme() != null)
                            PrefsManager.setTheme(HubActivity.this, res.getUser().getSettings().getTheme());
                        if (res.getUser().getSettings().getLanguage() != null)
                            PrefsManager.setLanguage(HubActivity.this, res.getUser().getSettings().getLanguage());
                    }
                    PrefsManager.setStorySeen(HubActivity.this, res.getUser().isStorySeen());
                }
                showContent();
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                if (isFinishing()) return;
                showContent();
            }
        });
    }

    private void showContent() {
        if (isFinishing()) return;
        binding.shimmerLayout.getRoot().stopShimmer();
        binding.shimmerLayout.getRoot().setVisibility(View.GONE);
        binding.mainContent.setVisibility(View.VISIBLE);
    }

    private void navigateTo(Class<?> cls) {
        navigateWithAnim(new Intent(this, cls));
    }

    private void navigateWithAnim(Intent intent) {
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
