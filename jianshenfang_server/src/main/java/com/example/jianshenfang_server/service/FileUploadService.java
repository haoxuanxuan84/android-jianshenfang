package com.example.jianshenfang_server.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileUploadService {

    @Value("${upload.path}")
    private String uploadPath;

    private Path uploadRoot;

    @PostConstruct
    public void init() throws IOException {
        uploadRoot = Path.of(uploadPath).toAbsolutePath().normalize();
        Files.createDirectories(uploadRoot);
    }

    public String saveAvatar(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : ".jpg";
        String fileName = "avatar/" + UUID.randomUUID().toString().replace("-", "") + suffix;
        Path destPath = uploadRoot.resolve(fileName);
        Files.createDirectories(destPath.getParent());
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, destPath, StandardCopyOption.REPLACE_EXISTING);
        }
        return "uploads/" + fileName.replace("\\", "/");
    }
}
