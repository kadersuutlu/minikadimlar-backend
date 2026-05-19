package com.juniorscenter.minikadimlar.service.mappers;

import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FileUrlMapper {

    private final String publicBaseUrl;

    public FileUrlMapper(@Value("${app.public-base-url:}") String publicBaseUrl) {
        this.publicBaseUrl = trimTrailingSlash(publicBaseUrl);
    }

    @Named("toPublicFileUrl")
    public String toPublicFileUrl(String storedValue) {
        if (storedValue == null || storedValue.isBlank()) {
            return storedValue;
        }

        if (storedValue.startsWith("http://") || storedValue.startsWith("https://")) {
            return storedValue;
        }

        if (publicBaseUrl == null || publicBaseUrl.isBlank()) {
            return storedValue;
        }

        String path = storedValue;
        while (path.startsWith("/")) {
            path = path.substring(1);
        }

        if (!path.startsWith("uploads/")) {
            path = "uploads/" + path;
        }

        return publicBaseUrl + "/" + path;
    }

    private String trimTrailingSlash(String value) {
        if (value == null) {
            return null;
        }

        String result = value.trim();
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }
}
