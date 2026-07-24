package com.churchkoncho.app;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.churchkoncho.app.api.RetrofitClient;
import com.churchkoncho.app.api.models.AuthResponse;
import com.churchkoncho.app.data.PrefsManager;
import com.churchkoncho.app.databinding.ActivityStoryBinding;
import com.churchkoncho.app.util.NetworkUtils;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StoryActivity extends AppCompatActivity {
    private ActivityStoryBinding binding;
    private int currentScene = 0;
    private String[][] scenes;
    private Call<AuthResponse> storyCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ChurchKonchoApp.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityStoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        scenes = new String[][] {
            {getString(R.string.story_scene_1_title), getString(R.string.story_scene_1_text)},
            {getString(R.string.story_scene_2_title), getString(R.string.story_scene_2_text)},
            {getString(R.string.story_scene_3_title), getString(R.string.story_scene_3_text)},
            {getString(R.string.story_scene_4_title), getString(R.string.story_scene_4_text)},
            {getString(R.string.story_scene_5_title), getString(R.string.story_scene_5_text)},
            {getString(R.string.story_scene_6_title), getString(R.string.story_scene_6_text)}
        };

        binding.btnBack.setOnClickListener(v -> finish());
        binding.tvSkip.setOnClickListener(v -> finish());
        binding.btnPrev.setOnClickListener(v -> prevScene());
        binding.btnNext.setOnClickListener(v -> nextScene());

        showScene(0);
        markStorySeen();
    }

    @Override
    protected void onDestroy() {
        if (storyCall != null) storyCall.cancel();
        super.onDestroy();
    }

    private void showScene(int index) {
        currentScene = index;
        binding.tvSceneTitle.setText(scenes[index][0]);
        binding.tvSceneText.setText(scenes[index][1]);
        binding.tvSceneCounter.setText(getString(R.string.scene_counter, index + 1, scenes.length));
        binding.btnPrev.setVisibility(index > 0 ? View.VISIBLE : View.INVISIBLE);
        binding.btnNext.setVisibility(index < scenes.length - 1 ? View.VISIBLE : View.INVISIBLE);
        binding.tvSkip.setText(index == scenes.length - 1 ? R.string.finish : R.string.skip);
    }

    private void prevScene() {
        if (currentScene > 0) showScene(currentScene - 1);
    }

    private void nextScene() {
        if (currentScene < scenes.length - 1) {
            showScene(currentScene + 1);
        } else {
            finish();
        }
    }

    private void markStorySeen() {
        if (!NetworkUtils.isOnline(this)) {
            PrefsManager.setStorySeen(this, true);
            return;
        }
        storyCall = RetrofitClient.getApi(this).markStorySeen();
        storyCall.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                PrefsManager.setStorySeen(StoryActivity.this, true);
            }
            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                PrefsManager.setStorySeen(StoryActivity.this, true);
            }
        });
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
