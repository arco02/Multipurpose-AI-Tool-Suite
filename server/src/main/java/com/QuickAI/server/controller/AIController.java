package com.QuickAI.server.controller;

import com.QuickAI.server.service.AIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIService aiService;

    private String getCurrentUserId() {
        return (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    // 1. Generate Article
    @PostMapping("/generate-article")
    public ResponseEntity<?> generateArticle(@RequestBody Map<String, Object> payload) {
        try {
            String userId = getCurrentUserId();
            String prompt = (String) payload.get("prompt");
            // Default to 500 if length is missing or invalid
            int length = payload.get("length") instanceof Integer ? (Integer) payload.get("length") : 500;

            String content = aiService.generateArticle(userId, prompt, length);
            return ResponseEntity.ok(Map.of("success", true, "content", content));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 2. Generate Blog Title
    @PostMapping("/generate-blog-title")
    public ResponseEntity<?> generateBlogTitle(@RequestBody Map<String, String> payload) {
        try {
            String userId = getCurrentUserId();
            String prompt = payload.get("prompt");

            String content = aiService.generateBlogTitle(userId, prompt);
            return ResponseEntity.ok(Map.of("success", true, "content", content));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 3. Generate Image
    @PostMapping("/generate-image")
    public ResponseEntity<?> generateImage(@RequestBody Map<String, Object> payload) {
        try {
            String userId = getCurrentUserId();
            String prompt = (String) payload.get("prompt");
            boolean publish = (Boolean) payload.getOrDefault("publish", false);

            String imageUrl = aiService.generateImage(userId, prompt, publish);
            return ResponseEntity.ok(Map.of("success", true, "content", imageUrl));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 4. Remove Background (Multipart File)
    @PostMapping("/remove-image-background")
    public ResponseEntity<?> removeImageBackground(@RequestParam("image") MultipartFile image) {
        try {
            String userId = getCurrentUserId();
            String imageUrl = aiService.removeImageBackground(userId, image);
            return ResponseEntity.ok(Map.of("success", true, "content", imageUrl));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 5. Remove Object (Multipart File + Text)
    @PostMapping("/remove-image-object")
    public ResponseEntity<?> removeImageObject(@RequestParam("image") MultipartFile image, 
                                               @RequestParam("object") String objectToRemove) {
        try {
            String userId = getCurrentUserId();
            String imageUrl = aiService.removeImageObject(userId, image, objectToRemove);
            return ResponseEntity.ok(Map.of("success", true, "content", imageUrl));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 6. Resume Review (Multipart File - PDF)
    @PostMapping("/resume-review")
    public ResponseEntity<?> resumeReview(@RequestParam("resume") MultipartFile resume) {
        try {
            String userId = getCurrentUserId();
            String review = aiService.reviewResume(userId, resume);
            return ResponseEntity.ok(Map.of("success", true, "content", review));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
}