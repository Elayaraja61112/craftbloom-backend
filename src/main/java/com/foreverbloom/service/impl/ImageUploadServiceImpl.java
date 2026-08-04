package com.foreverbloom.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.foreverbloom.exception.BadRequestException;
import com.foreverbloom.service.ImageUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImageUploadServiceImpl implements ImageUploadService {

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
    private static final String FOLDER = "foreverbloom/products";
    private static final Set<String> ALLOWED_CONTENT_TYPES =
            Set.of("image/jpeg", "image/jpg", "image/png", "image/webp", "image/gif", "image/bmp");

    private final Cloudinary cloudinary;

    @Override
    public String uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please provide an image file");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("Image size must not exceed 5 MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException("Only image files are allowed (jpeg, png, webp, gif, bmp)");
        }

        try {
            Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                    "folder", FOLDER,
                    "public_id", UUID.randomUUID().toString(),
                    "resource_type", "image"));
            String url = (String) result.get("secure_url");
            if (url == null) {
                url = (String) result.get("url");
            }
            if (url == null) {
                throw new BadRequestException("Image upload succeeded but no URL was returned");
            }
            return url;
        } catch (IOException e) {
            log.error("Cloudinary upload failed", e);
            throw new BadRequestException("Image upload failed: " + e.getMessage());
        }
    }

    @Override
    public void deleteImage(String publicId) {
        if (publicId == null || publicId.isBlank()) {
            return;
        }
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (IOException e) {
            log.warn("Cloudinary delete failed for public id '{}': {}", publicId, e.getMessage());
        }
    }
}
