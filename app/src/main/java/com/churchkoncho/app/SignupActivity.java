package com.churchkoncho.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.churchkoncho.app.api.RetrofitClient;
import com.churchkoncho.app.api.models.AuthResponse;
import com.churchkoncho.app.data.PrefsManager;
import com.churchkoncho.app.databinding.ActivitySignupBinding;
import com.churchkoncho.app.util.NetworkUtils;
import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignupActivity extends AppCompatActivity {
    private ActivitySignupBinding binding;
    private Call<AuthResponse> signupCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnSignup.setOnClickListener(v -> attemptSignup());

        binding.etConfirmPassword.setOnEditorActionListener((v, id, event) -> {
            if (id == EditorInfo.IME_ACTION_DONE) {
                attemptSignup();
                return true;
            }
            return false;
        });

        binding.tvLogin.setOnClickListener(v -> {
            if (!isFinishing()) {
                Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                finish();
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (signupCall != null) signupCall.cancel();
        super.onDestroy();
    }

    private void attemptSignup() {
        String username = binding.etUsername.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirm = binding.etConfirmPassword.getText().toString().trim();

        binding.tvError.setVisibility(View.GONE);

        if (username.isEmpty()) {
            showError(getString(R.string.error_username_empty));
            binding.etUsername.requestFocus();
            return;
        }
        if (username.length() < 3) {
            showError(getString(R.string.error_username_short));
            binding.etUsername.requestFocus();
            return;
        }
        if (email.isEmpty()) {
            showError(getString(R.string.error_email_empty));
            binding.etEmail.requestFocus();
            return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(getString(R.string.error_email_invalid));
            binding.etEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            showError(getString(R.string.error_password_empty));
            binding.etPassword.requestFocus();
            return;
        }
        if (password.length() < 6) {
            showError(getString(R.string.error_password_short));
            binding.etPassword.requestFocus();
            return;
        }
        if (!password.equals(confirm)) {
            showError(getString(R.string.error_password_mismatch));
            binding.etConfirmPassword.requestFocus();
            return;
        }

        if (!NetworkUtils.isOnline(this)) {
            showError(getString(R.string.error_network));
            return;
        }

        setLoading(true);

        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("email", email);
        body.put("password", password);

        signupCall = RetrofitClient.getApi(this).register(body);
        signupCall.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (isFinishing()) return;
                setLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse res = response.body();
                    if (res.getToken() != null && res.getUser() != null) {
                        PrefsManager.saveAuth(SignupActivity.this,
                                res.getToken(),
                                res.getUser().getId(),
                                res.getUser().getUsername(),
                                res.getUser().getEmail());
                        syncUserPrefs(res.getUser());
                        navigateToHub();
                    } else {
                        showError(getString(R.string.error_signup_failed));
                    }
                } else if (response.code() == 409) {
                    showError(getString(R.string.error_account_exists));
                } else {
                    showError(getString(R.string.error_signup_failed));
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                if (isFinishing()) return;
                setLoading(false);
                if (!call.isCanceled()) {
                    showError(getString(R.string.error_network));
                }
            }
        });
    }

    private void syncUserPrefs(com.churchkoncho.app.api.models.User user) {
        if (user.getSettings() != null) {
            if (user.getSettings().getTheme() != null)
                PrefsManager.setTheme(this, user.getSettings().getTheme());
            if (user.getSettings().getLanguage() != null)
                PrefsManager.setLanguage(this, user.getSettings().getLanguage());
        }
        if (user.getPersona() != null && user.getPersona().getName() != null) {
            PrefsManager.setPersona(this, user.getPersona().getName());
        }
        PrefsManager.setStorySeen(this, user.isStorySeen());
    }

    private void navigateToHub() {
        if (isFinishing()) return;
        Intent intent = new Intent(SignupActivity.this, HubActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        overridePendingTransition(R.anim.fade_in, R.anim.fade_in);
        finish();
    }

    private void showError(String msg) {
        binding.tvError.setText(msg);
        binding.tvError.setVisibility(View.VISIBLE);
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnSignup.setEnabled(!loading);
        binding.etUsername.setEnabled(!loading);
        binding.etEmail.setEnabled(!loading);
        binding.etPassword.setEnabled(!loading);
        binding.etConfirmPassword.setEnabled(!loading);
        binding.btnSignup.setText(loading ? "" : getString(R.string.signup));
    }
}
