package com.example.reviewgenerator;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private EditText tokenInput;
    private EditText apiUrlInput;
    private EditText defaultCustomSpInput;
    private EditText defaultCustomUpInput;
    private Button saveButton;
    private ImageView backButton;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = getSharedPreferences("app_config", MODE_PRIVATE);

        initViews();
        loadSettings();
        setupListeners();
    }

    private void initViews() {
        tokenInput = findViewById(R.id.tokenInput);
        apiUrlInput = findViewById(R.id.apiUrlInput);
        defaultCustomSpInput = findViewById(R.id.defaultCustomSpInput);
        defaultCustomUpInput = findViewById(R.id.defaultCustomUpInput);
        saveButton = findViewById(R.id.saveButton);
        backButton = findViewById(R.id.backButton);
    }

    private void loadSettings() {
        String token = prefs.getString("api_token", "");
        String apiUrl = prefs.getString("api_url", "https://wxxw2q4khx.coze.site/run");
        String defaultSp = prefs.getString("default_custom_sp", "你是一位美食评论家，擅长写出真实自然的评价。");
        String defaultUp = prefs.getString("default_custom_up", "餐厅：{{ shop_name }}\n菜品：{{ dishes }}\n评价类型：{{ rating_type }}\n\n请写一段100字以上的评价。");

        tokenInput.setText(token);
        apiUrlInput.setText(apiUrl);
        defaultCustomSpInput.setText(defaultSp);
        defaultCustomUpInput.setText(defaultUp);
    }

    private void setupListeners() {
        saveButton.setOnClickListener(v -> saveSettings());
        backButton.setOnClickListener(v -> finish());
    }

    private void saveSettings() {
        String token = tokenInput.getText().toString().trim();
        String apiUrl = apiUrlInput.getText().toString().trim();
        String defaultSp = defaultCustomSpInput.getText().toString().trim();
        String defaultUp = defaultCustomUpInput.getText().toString().trim();

        if (token.isEmpty()) {
            tokenInput.setError("请输入API Token");
            tokenInput.requestFocus();
            return;
        }

        if (apiUrl.isEmpty()) {
            apiUrlInput.setError("请输入API地址");
            apiUrlInput.requestFocus();
            return;
        }

        prefs.edit()
            .putString("api_token", token)
            .putString("api_url", apiUrl)
            .putString("default_custom_sp", defaultSp)
            .putString("default_custom_up", defaultUp)
            .apply();

        Toast.makeText(this, "设置已保存", Toast.LENGTH_SHORT).show();
        finish();
    }
}
