package org.example.food_app_frontend.request;

import lombok.Getter;

import java.util.List;

@Getter
public class SearchRequest {
    // Getters and Setters
    private String search;
    private List<String> keywords;

    public SearchRequest(String search, List<String> keywords) {
        this.search = search;
        this.keywords = keywords;
    }
}