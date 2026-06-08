package com.example.reviewgenerator;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.reviewgenerator.api.CozeApiService;
import com.example.reviewgenerator.model.ReviewRequest;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText shopNameInput;
    private EditText dishesInput;
    private RadioGroup ratingGroup;
    private SwitchMaterial customPromptSwitch;
    private LinearLayout customPromptToggle;
    private LinearLayout customPromptContainer;
    private EditText customSpInput;
    private EditText customUpInput;
    private Button generateButton;
    private ProgressBar progressBar;
    private View resultCard;
    private TextView reviewText;
    private Button copyButton;
    private Button editButton;

    private SharedPreferences prefs;
    private CozeApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("app_config", MODE_PRIVATE);
        apiService = new CozeApiService();

        initViews();
        setupListeners();
    }

    private void initViews() {
        shopNameInput = findViewById(R.id.shopNameInput);
        dishesInput = findViewById(R.id.dishesInput);
        ratingGroup = findViewById(R.id.ratingGroup);
        customPromptSwitch = findViewById(R.id.customPromptSwitch);
        customPromptToggle = findViewById(R.id.customPromptToggle);
        customPromptContainer = findViewById(R.id.customPromptContainer);
        customSpInput = findViewById(R.id.customSpInput);
        customUpInput = findViewById(R.id.customUpInput);
        generateButton = findViewById(R.id.generateButton);
        progressBar = findViewById(R.id.progressBar);
        resultCard = findViewById(R.id.resultCard);
        reviewText = findViewById(R.id.reviewText);
        copyButton = findViewById(R.id.copyButton);
        editButton = findViewById(R.id.editButton);

        String savedSp = prefs.getString("custom_sp", "");
        String savedUp = prefs.getString("custom_up", "");
        if (!savedSp.isEmpty()) {
            customSpInput.setText(savedSp);
        }
        if (!savedUp.isEmpty()) {
            customUpInput.setText(savedUp);
        }
    }

    private void setupListeners() {
        customPromptToggle.setOnClickListener(v -> {
            boolean isChecked = !customPromptSwitch.isChecked();
            customPromptSwitch.setChecked(isChecked);
            customPromptContainer.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        });

        customPromptSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            customPromptContainer.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        });

        generateButton.setOnClickListener(v -> generateReview());

        copyButton.setOnClickListener(v -> copyReview());

        editButton.setOnClickListener(v -> editReview());
    }

    private void generateReview() {
        String shopName = shopNameInput.getText().toString().trim();
        String dishesStr = dishesInput.getText().toString().trim();

        if (shopName.isEmpty()) {
            showInputError(shopNameInput, "请输入店铺名");
            return;
        }

        if (dishesStr.isEmpty()) {
            showInputError(dishesInput, "请输入菜品");
            return;
        }

        String token = prefs.getString("api_token", "");
        if (token.isEmpty()) {
            Toast.makeText(this, "请先在设置中配置API Token", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            return;
        }

        List<String> dishes = Arrays.asList(dishesStr.split("[,，、]"));
        for (int i = 0; i < dishes.size(); i++) {
            dishes.set(i, dishes.get(i).trim());
        }

        String ratingType = getSelectedRating();

        String customSp = null;
        String customUp = null;
        if (customPromptSwitch.isChecked()) {
            customSp = customSpInput.getText().toString().trim();
            customUp = customUpInput.getText().toString().trim();
            prefs.edit()
                .putString("custom_sp", customSp)
                .putString("custom_up", customUp)
                .apply();
        }

        ReviewRequest request = new ReviewRequest(shopName, dishes, ratingType, customSp, customUp);

        showLoading(true);

        apiService.generateReview(token, request, new CozeApiService.ReviewCallback() {
            @Override
            public void onSuccess(String review) {
                runOnUiThread(() -> {
                    showLoading(false);
                    showResult(review);
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(MainActivity.this, "生成失败: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private String getSelectedRating() {
        int checkedId = ratingGroup.getCheckedRadioButtonId();
        if (checkedId == R.id.ratingGood) {
            return "好评";
        } else if (checkedId == R.id.ratingNeutral) {
            return "中评";
        } else {
            return "差评";
        }
    }

    private void showInputError(EditText editText, String message) {
        editText.requestFocus();
        editText.setAlpha(0.5f);
        editText.animate().alpha(1f).setDuration(500).start();
        
        com.google.android.material.snackbar.Snackbar snackbar = 
            com.google.android.material.snackbar.Snackbar.make(
                findViewById(android.R.id.content), 
                message, 
                com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
            );
        snackbar.setBackgroundTint(getColor(R.color.secondary));
        snackbar.setTextColor(getColor(R.color.text_primary));
        snackbar.show();
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        generateButton.setEnabled(!show);
        generateButton.setText(show ? "生成中..." : "生成评价");
    }

    private void showResult(String review) {
        reviewText.setText(review);
        resultCard.setVisibility(View.VISIBLE);
    }

    private void copyReview() {
        String text = reviewText.getText().toString();
        if (!text.isEmpty()) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("review", text);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "已复制到剪贴板", Toast.LENGTH_SHORT).show();
        }
    }

    private void editReview() {
        String text = reviewText.getText().toString();
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(intent, "编辑评价"));
    }
}
