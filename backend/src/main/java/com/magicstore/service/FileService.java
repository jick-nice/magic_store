package com.magicstore.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;

@Service
public class FileService {

    @Value("${app.file.avatar-dir}")
    private String avatarDir;

    @PostConstruct
    public void init() throws IOException {
        Path uploadPath = Paths.get(System.getProperty("user.dir"), avatarDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
    }

    public String saveAvatar(MultipartFile file) throws IOException {
        // 生成唯一文件名
        String fileName = UUID.randomUUID().toString() + getFileExtension(file.getOriginalFilename());
        Path filePath = Paths.get(System.getProperty("user.dir"), avatarDir, fileName);

        // 保存文件
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // 返回相对路径，添加 /api 前缀
        return "/api/avatars/" + fileName;
    }

    public String saveImage(MultipartFile file) throws IOException {
        // 生成唯一文件名
        String fileName = UUID.randomUUID().toString() + getFileExtension(file.getOriginalFilename());
        Path filePath = Paths.get(System.getProperty("user.dir"), avatarDir, fileName);

        // 保存文件
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // 返回相对路径
        return "/api/img/" + fileName;
    }

    private String getFileExtension(String fileName) {
        if (fileName == null)
            return ".png";
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex == -1 ? ".png" : fileName.substring(lastDotIndex);
    }
}
