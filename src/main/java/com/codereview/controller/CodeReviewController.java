package com.codereview.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CodeReviewController {

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("title", "AI Code Review Tool");
        return "index";
    }
}
