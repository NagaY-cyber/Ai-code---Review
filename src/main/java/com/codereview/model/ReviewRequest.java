package com.codereview.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ReviewRequest {

    @NotBlank(message = "Code snippet cannot be empty")
    @Size(max = 10000, message = "Code snippet must not exceed 10,000 characters")
    private String code;

    @NotBlank(message = "Language cannot be empty")
    private String language;

    public ReviewRequest() {}

    public ReviewRequest(String code, String language) {
        this.code = code;
        this.language = language;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
}
