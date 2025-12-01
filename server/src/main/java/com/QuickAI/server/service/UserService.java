package com.QuickAI.server.service;

import com.QuickAI.server.model.Creation;
import com.QuickAI.server.repository.CreationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final CreationRepository creationRepository;

    public List<Creation> getUserCreations(String userId) {
        return creationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Creation> getPublishedCreations() {
        return creationRepository.findByPublishTrueOrderByCreatedAtDesc();
    }

    @Transactional
    public String toggleLikeCreation(String userId, Long creationId) {
        Optional<Creation> creationOpt = creationRepository.findById(creationId);

        if (creationOpt.isEmpty()) {
            throw new RuntimeException("Creation not found");
        }

        Creation creation = creationOpt.get();
        List<String> likes = creation.getLikes();

        if (likes == null) {
            likes = new java.util.ArrayList<>();
            creation.setLikes(likes);
        }

        String message;
        if (likes.contains(userId)) {
            likes.remove(userId);
            message = "Creation Unliked";
        } else {
            likes.add(userId);
            message = "Creation Liked";
        }

        creationRepository.save(creation);
        return message;
    }
}