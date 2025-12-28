package com.juniorscenter.minikadimlar.core.file;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "file.storage.type", havingValue = "supabase")
public class SupabaseFileStorageService implements FileStorageService {

    private final RestTemplate restTemplate;
    private final String supabaseUrl;
    private final String bucket;
    private final String serviceRoleKey;
    private final MessageSource messageSource;

    public SupabaseFileStorageService(
            @Value("${supabase.url:}") String supabaseUrl,
            @Value("${supabase.storage.bucket:}") String bucket,
            @Value("${supabase.service-role-key:}") String serviceRoleKey,
            MessageSource messageSource
    ) {
        this.restTemplate = new RestTemplate();
        this.supabaseUrl = trimTrailingSlash(supabaseUrl);
        this.bucket = bucket;
        this.serviceRoleKey = serviceRoleKey;
        this.messageSource = messageSource;

        if (this.supabaseUrl == null || this.supabaseUrl.isBlank()) {
            throw new IllegalStateException("supabase.url is required when file.storage.type=supabase");
        }
        if (this.bucket == null || this.bucket.isBlank()) {
            throw new IllegalStateException("supabase.storage.bucket is required when file.storage.type=supabase");
        }
        if (this.serviceRoleKey == null || this.serviceRoleKey.isBlank()) {
            throw new IllegalStateException("supabase.service-role-key is required when file.storage.type=supabase");
        }
    }

    @Override
    public String save(MultipartFile file, String prefix) {
        validateFile(file);

        try {
            String ext = getFileExtension(Objects.requireNonNull(file.getOriginalFilename()));
            String objectPath = normalizePrefix(prefix) + "/" + UUID.randomUUID() + ext;

            String uploadUrl = supabaseUrl + "/storage/v1/object/" + urlEncode(bucket) + "/" + urlEncodePath(objectPath);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + serviceRoleKey);
            headers.set("apikey", serviceRoleKey);
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.set("x-upsert", "true");

            HttpEntity<byte[]> entity = new HttpEntity<>(file.getBytes(), headers);
            ResponseEntity<String> resp = restTemplate.exchange(uploadUrl, HttpMethod.POST, entity, String.class);

            if (!resp.getStatusCode().is2xxSuccessful()) {
                throw new BusinessException(msg("file.upload.failed"));
            }

            return publicUrl(objectPath);
        } catch (IOException ex) {
            throw new BusinessException(msg("file.upload.failed"));
        }
    }

    @Override
    public void delete(String storedValue) {
        String objectPath = extractObjectPathFromStoredValue(storedValue);
        if (objectPath == null || objectPath.isBlank()) {
            return;
        }

        String deleteUrl = supabaseUrl + "/storage/v1/object/" + urlEncode(bucket) + "/" + urlEncodePath(objectPath);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + serviceRoleKey);
        headers.set("apikey", serviceRoleKey);

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        restTemplate.exchange(deleteUrl, HttpMethod.DELETE, entity, String.class);
    }

    private String publicUrl(String objectPath) {
        return supabaseUrl + "/storage/v1/object/public/" + bucket + "/" + objectPath;
    }

    private String extractObjectPathFromStoredValue(String storedValue) {
        if (storedValue == null || storedValue.isBlank()) {
            return null;
        }

        String marker = "/storage/v1/object/public/" + bucket + "/";
        int idx = storedValue.indexOf(marker);
        if (idx >= 0) {
            return storedValue.substring(idx + marker.length());
        }

        return storedValue;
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

        String ext = getFileExtension(fileName).toLowerCase();
        if (!ext.matches("\\.(jpg|jpeg|png|gif)$")) {
            throw new BusinessException(msg("file.type.not.allowed"));
        }
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }

    private String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex > 0 ? fileName.substring(lastDotIndex) : "";
    }

    private String normalizePrefix(String prefix) {
        if (prefix == null || prefix.isBlank()) {
            return "uploads";
        }
        String p = prefix;
        while (p.startsWith("/")) {
            p = p.substring(1);
        }
        while (p.endsWith("/")) {
            p = p.substring(0, p.length() - 1);
        }
        return p;
    }

    private String trimTrailingSlash(String url) {
        if (url == null) {
            return null;
        }
        if (url.endsWith("/")) {
            return url.substring(0, url.length() - 1);
        }
        return url;
    }

    private String urlEncode(String v) {
        return java.net.URLEncoder.encode(v, StandardCharsets.UTF_8);
    }

    private String urlEncodePath(String path) {
        String[] parts = path.split("/");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) sb.append('/');
            sb.append(urlEncode(parts[i]));
        }
        return sb.toString();
    }
}
