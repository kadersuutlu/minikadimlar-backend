package com.juniorscenter.minikadimlar.core.file;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;

public class FileHelper {
    
    private final String uploadDir;
    
    public FileHelper(String uploadDir) {
        this.uploadDir = uploadDir;
        createUploadDirectoryIfNotExists();
    }
    
    private void createUploadDirectoryIfNotExists() {
        try {
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
        } catch (IOException e) {
            throw new BusinessException("file.directory.create.error");
        }
    }
    
    public String saveFile(MultipartFile file) {
        validateFile(file);
        
        try {
            String fileName = generateUniqueFileName(Objects.requireNonNull(file.getOriginalFilename()));
            Path targetLocation = Paths.get(uploadDir).resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (IOException ex) {
            throw new BusinessException("file.upload.failed");
        }
    }
    
    public void deleteFile(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return;
        }
        
        try {
            Path filePath = Paths.get(uploadDir).resolve(fileName).normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            throw new BusinessException("file.delete.failed");
        }
    }
    
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("file.empty");
        }
        
        String fileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
        
        // Check for path traversal attempts
        if (fileName.contains("..")) {
            throw new BusinessException("file.invalid.name");
        }
        
        // Check file size (max 5MB)
        long maxFileSize = 5 * 1024 * 1024; // 5MB
        if (file.getSize() > maxFileSize) {
            throw new BusinessException("file.too.large");
        }
        
        // Check file type
        String fileExtension = getFileExtension(fileName).toLowerCase();
        if (!isAllowedFileType(fileExtension)) {
            throw new BusinessException("file.type.not.allowed");
        }
    }
    
    private String generateUniqueFileName(String originalFileName) {
        String fileExtension = getFileExtension(originalFileName);
        return UUID.randomUUID().toString() + fileExtension;
    }
    
    private String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex > 0 ? fileName.substring(lastDotIndex) : "";
    }
    
    private boolean isAllowedFileType(String fileExtension) {
        // Add or remove file types as needed
        return fileExtension.matches("\\.(jpg|jpeg|png|gif)$");
    }
}
