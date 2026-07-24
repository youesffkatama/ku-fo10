package com.churchkoncho.app;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.churchkoncho.app.databinding.ActivityCopticBinding;

public class CopticActivity extends AppCompatActivity {
    private ActivityCopticBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ChurchKonchoApp.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityCopticBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());
        binding.tvContent.setText(R.string.coptic_full_content);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
