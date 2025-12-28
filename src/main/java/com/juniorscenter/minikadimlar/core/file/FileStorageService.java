package com.juniorscenter.minikadimlar.core.file;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String save(MultipartFile file, String prefix);

    void delete(String storedValue);
}
