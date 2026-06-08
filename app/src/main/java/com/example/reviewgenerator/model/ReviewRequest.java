package com.example.reviewgenerator.model;

import java.util.List;

public class ReviewRequest {
    private String shop_name;
    private List<String> dishes;
    private String rating_type;
    private String custom_sp;
    private String custom_up;
    private transient String apiUrl;

    public ReviewRequest(String shopName, List<String> dishes, String ratingType, String customSp, String customUp) {
        this.shop_name = shopName;
        this.dishes = dishes;
        this.rating_type = ratingType;
        this.custom_sp = customSp;
        this.custom_up = customUp;
    }

    public String getShopName() {
        return shop_name;
    }

    public void setShopName(String shopName) {
        this.shop_name = shopName;
    }

    public List<String> getDishes() {
        return dishes;
    }

    public void setDishes(List<String> dishes) {
        this.dishes = dishes;
    }

    public String getRatingType() {
        return rating_type;
    }

    public void setRatingType(String ratingType) {
        this.rating_type = ratingType;
    }

    public String getCustomSp() {
        return custom_sp;
    }

    public void setCustomSp(String customSp) {
        this.custom_sp = customSp;
    }

    public String getCustomUp() {
        return custom_up;
    }

    public void setCustomUp(String customUp) {
        this.custom_up = customUp;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }
}
