package com.example.reviewgenerator.api;

import com.example.reviewgenerator.model.ReviewRequest;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class CozeApiService {

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private final OkHttpClient client;
    private final Gson gson;

    public CozeApiService() {
        client = new OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build();
        gson = new Gson();
    }

    public interface ReviewCallback {
        void onSuccess(String review);
        void onError(String error);
    }

    public void generateReview(String token, ReviewRequest request, ReviewCallback callback) {
        String apiUrl = request.getApiUrl();
        if (apiUrl == null || apiUrl.isEmpty()) {
            apiUrl = "https://wxxw2q4khx.coze.site/run";
        }

        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("shop_name", request.getShopName());
        requestBody.add("dishes", gson.toJsonTree(request.getDishes()));
        requestBody.addProperty("rating_type", request.getRatingType());

        if (request.getCustomSp() != null && !request.getCustomSp().isEmpty()) {
            requestBody.addProperty("custom_sp", request.getCustomSp());
        }
        if (request.getCustomUp() != null && !request.getCustomUp().isEmpty()) {
            requestBody.addProperty("custom_up", request.getCustomUp());
        }

        RequestBody body = RequestBody.create(requestBody.toString(), JSON);

        Request httpRequest = new Request.Builder()
            .url(apiUrl)
            .post(body)
            .addHeader("Authorization", "Bearer " + token)
            .addHeader("Content-Type", "application/json")
            .build();

        client.newCall(httpRequest).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("网络请求失败: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    if (!response.isSuccessful()) {
                        callback.onError("请求失败，状态码: " + response.code());
                        return;
                    }

                    String responseBody = response.body().string();
                    JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();

                    if (jsonResponse.has("review")) {
                        callback.onSuccess(jsonResponse.get("review").getAsString());
                    } else if (jsonResponse.has("data")) {
                        JsonObject data = jsonResponse.getAsJsonObject("data");
                        if (data.has("output")) {
                            callback.onSuccess(data.get("output").getAsString());
                        } else {
                            callback.onError("响应格式错误");
                        }
                    } else {
                        callback.onError("响应格式错误");
                    }
                } catch (Exception e) {
                    callback.onError("解析响应失败: " + e.getMessage());
                }
            }
        });
    }
}
