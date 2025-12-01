package com.QuickAI.server.service;

import com.QuickAI.server.model.Creation; // Make sure this matches your package (entity vs model)
import com.QuickAI.server.repository.CreationRepository;
import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.Loader; 
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap; 
import org.springframework.util.MultiValueMap;      
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AIService {

    private final ChatClient.Builder chatClientBuilder;
    private final CreationRepository creationRepository;
    private final Cloudinary cloudinary;

    @Value("${clipdrop.api.key}")
    private String clipdropApiKey;

    private void checkUsageLimit(String userId) {
        long usageCount = creationRepository.countByUserId(userId);
        if (usageCount >= 10) {
            // throw new RuntimeException("Free limit reached. Upgrade to continue.");
        }
    }

    public String generateArticle(String userId, String promptText, int length) {
        checkUsageLimit(userId);
        
        ChatClient chatClient = chatClientBuilder.build();
        String response = chatClient.prompt()
                .user(promptText)
                .call()
                .content();

        saveCreation(userId, promptText, response, "article", false);
        return response;
    }

    public String generateBlogTitle(String userId, String promptText) {
        checkUsageLimit(userId);

        ChatClient chatClient = chatClientBuilder.build();
        String response = chatClient.prompt()
                .user(promptText)
                .call()
                .content();

        saveCreation(userId, promptText, response, "blog-title", false);
        return response;
    }

    public String generateImage(String userId, String promptText, boolean publish) throws IOException {
        checkUsageLimit(userId);

        RestClient restClient = RestClient.create();

        
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("prompt", promptText);

        byte[] imageBytes = restClient.post()
                .uri("https://clipdrop-api.co/text-to-image/v1")
                .header("x-api-key", clipdropApiKey)
                .contentType(org.springframework.http.MediaType.MULTIPART_FORM_DATA)
                .body(body)
                .retrieve()
                .body(byte[].class);

        if (imageBytes == null) {
            throw new RuntimeException("Failed to generate image from AI provider");
        }

        Map uploadResult = cloudinary.uploader().upload(imageBytes, ObjectUtils.emptyMap());
        String secureUrl = (String) uploadResult.get("secure_url");

        saveCreation(userId, promptText, secureUrl, "image", publish);
        return secureUrl;
    }

    public String removeImageBackground(String userId, MultipartFile imageFile) throws IOException {
        checkUsageLimit(userId);

        
        Map uploadResult = cloudinary.uploader().upload(imageFile.getBytes(), ObjectUtils.asMap(
                "transformation", new Transformation().effect("background_removal")
        ));

        String secureUrl = (String) uploadResult.get("secure_url");
        saveCreation(userId, "Remove background from image", secureUrl, "image", false);
        return secureUrl;
    }

    public String removeImageObject(String userId, MultipartFile imageFile, String objectToRemove) throws IOException {
        checkUsageLimit(userId);

        Map uploadResult = cloudinary.uploader().upload(imageFile.getBytes(), ObjectUtils.emptyMap());
        String publicId = (String) uploadResult.get("public_id");

        String imageUrl = cloudinary.url()
                .transformation(new Transformation().effect("gen_remove:" + objectToRemove))
                .resourceType("image")
                .generate(publicId);

        saveCreation(userId, "Removed " + objectToRemove + " from image", imageUrl, "image", false);
        return imageUrl;
    }

    public String reviewResume(String userId, MultipartFile resumeFile) throws IOException {
        checkUsageLimit(userId);

        if (resumeFile.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("Resume file size exceeds allowed size (5MB).");
        }

        String pdfText;

        try (PDDocument document = Loader.loadPDF(resumeFile.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            pdfText = stripper.getText(document);
        }

        String prompt = "Review the following resume...: \n\n" + pdfText;

        ChatClient chatClient = chatClientBuilder.build();
        String response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        saveCreation(userId, "Review the uploaded resume", response, "resume-review", false);
        return response;
    }

    @Transactional
    protected void saveCreation(String userId, String prompt, String content, String type, boolean publish) {
        Creation creation = Creation.builder()
                .userId(userId)
                .prompt(prompt)
                .content(content)
                .type(type)
                .publish(publish)
                .build();
        creationRepository.save(creation);
    }
}