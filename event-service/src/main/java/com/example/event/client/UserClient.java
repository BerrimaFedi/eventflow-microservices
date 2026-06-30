package com.example.event.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service")
public interface UserClient {
    // This is just a placeholder to show inter-service communication
    // In a real scenario, we might want to check if a user exists by ID
    @GetMapping("/api/users/{id}")
    Object getUserById(@PathVariable("id") Long id);
}
