package com.codereview.controller;

import com.codereview.model.ReviewRequest;
import com.codereview.model.ReviewResponse;
import com.codereview.service.AIReviewService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final AIReviewService aiReviewService;

    public ApiController(AIReviewService aiReviewService) {
        this.aiReviewService = aiReviewService;
    }

    @PostMapping("/review")
    public ResponseEntity<ReviewResponse> reviewCode(@Valid @RequestBody ReviewRequest request) {
        ReviewResponse response = aiReviewService.reviewCode(request);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.internalServerError().body(response);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "AI Code Review Tool",
            "version", "1.0.0"
        ));
    }
}
