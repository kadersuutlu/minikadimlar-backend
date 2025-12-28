package com.juniorscenter.minikadimlar.core.file;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "file.storage.type", havingValue = "local", matchIfMissing = true)
public class LocalFileStorageService implements FileStorageService {

    private final String uploadDir;
    private final MessageSource messageSource;

    public LocalFileStorageService(@Value("${file.upload-dir:uploads}") String uploadDir,
                                  MessageSource messageSource) {
        this.uploadDir = uploadDir;
        this.messageSource = messageSource;
        createUploadDirectoryIfNotExists();
    }

    @Override
    public String save(MultipartFile file, String prefix) {
        validateFile(file);

        try {
            String fileName = generateUniqueFileName(Objects.requireNonNull(file.getOriginalFilename()));
            Path targetLocation = Paths.get(uploadDir).resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (IOException ex) {
            throw new BusinessException(msg("file.upload.failed"));
        }
    }

    @Override
    public void delete(String storedValue) {
        if (storedValue == null || storedValue.isEmpty()) {
            return;
        }

        try {
            Path filePath = Paths.get(uploadDir).resolve(storedValue).normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            throw new BusinessException(msg("file.delete.failed"));
        }
    }

    private void createUploadDirectoryIfNotExists() {
        try {
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
        } catch (IOException e) {
            throw new BusinessException(msg("file.directory.create.error"));
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(msg("file.empty"));
        }

        String fileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
        if (fileName.contains("..")) {
            throw new BusinessException(msg("file.invalid.name"));
        }

        long maxFileSize = 5 * 1024 * 1024;
        if (file.getSize() > maxFileSize) {
            throw new BusinessException(msg("file.too.large"));
        }

        String fileExtension = getFileExtension(fileName).toLowerCase();
        if (!isAllowedFileType(fileExtension)) {
            throw new BusinessException(msg("file.type.not.allowed"));
        }
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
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
        return fileExtension.matches("\\.(jpg|jpeg|png|gif)$");
    }
}
