package com.example.ezrx.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    // Root URL
    @GetMapping("/")
    public String home() {
        return " EzRx Application is running!";
    }

    // Optional health check
    @GetMapping("/health")
    public String health() {
        return "Application is healthy!";
    }
}
