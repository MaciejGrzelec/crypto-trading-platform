package com.crypto.user.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class ServiceInfoController {

    private final String port;

    public ServiceInfoController(
            @Value("${server.port}") String port
    ) {
        this.port = port;
    }

    @GetMapping("/status")
    public ServiceStatusResponse getStatus() {

        return new ServiceStatusResponse(
                "user-service",
                "RUNNING",
                port
        );
    }

    public record ServiceStatusResponse(
            String service,
            String status,
            String port
    ) {
    }
}