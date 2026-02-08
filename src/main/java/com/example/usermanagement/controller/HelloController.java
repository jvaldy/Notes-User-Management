package com.example.usermanagement.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    /**
     * Simple GET endpoint to demonstrate HTTP request-response flow.
     */
    @GetMapping("/hello")
    public String hello() {
        return "Hello, user!";
    }
}
