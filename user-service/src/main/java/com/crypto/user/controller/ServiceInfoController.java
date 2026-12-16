package com.crypto.user.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class ServiceInfoController {

    @GetMapping("/status")
    public ServiceStatusResponse getStatus() {
        return new ServiceStatusResponse("user-service", "RUNNING");
    }

    public record ServiceStatusResponse(String service, String status) {
    }
}