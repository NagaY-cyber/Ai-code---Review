package com.codereview.model;

public class ReviewResponse {

    private boolean success;
    private String review;
    private String error;
    private String language;
    private long processingTimeMs;

    public ReviewResponse() {}

    public static ReviewResponse success(String review, String language, long processingTimeMs) {
        ReviewResponse response = new ReviewResponse();
        response.success = true;
        response.review = review;
        response.language = language;
        response.processingTimeMs = processingTimeMs;
        return response;
    }

    public static ReviewResponse error(String error) {
        ReviewResponse response = new ReviewResponse();
        response.success = false;
        response.error = error;
        return response;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getReview() {
        return review;
    }

    public void setReview(String review) {
        this.review = review;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public long getProcessingTimeMs() {
        return processingTimeMs;
    }

    public void setProcessingTimeMs(long processingTimeMs) {
        this.processingTimeMs = processingTimeMs;
    }
}
