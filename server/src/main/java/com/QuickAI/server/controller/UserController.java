package com.QuickAI.server.controller;

import com.QuickAI.server.model.Creation;
import com.QuickAI.server.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // Helper to get current User ID from the JWT Token
    private String getCurrentUserId() {
        return (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @GetMapping("/get-user-creations")
    public ResponseEntity<?> getUserCreations() {
        try {
            String userId = getCurrentUserId();
            List<Creation> creations = userService.getUserCreations(userId);
            return ResponseEntity.ok(Map.of("success", true, "creations", creations));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/get-published-creations")
    public ResponseEntity<?> getPublishedCreations() {
        try {
            List<Creation> creations = userService.getPublishedCreations();
            return ResponseEntity.ok(Map.of("success", true, "creations", creations));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/toggle-like-creation")
    public ResponseEntity<?> toggleLikeCreation(@RequestBody Map<String, Long> payload) {
        try {
            String userId = getCurrentUserId();
            Long creationId = payload.get("id");

            if (creationId == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Creation ID is required"));
            }

            String message = userService.toggleLikeCreation(userId, creationId);
            return ResponseEntity.ok(Map.of("success", true, "message", message));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
}