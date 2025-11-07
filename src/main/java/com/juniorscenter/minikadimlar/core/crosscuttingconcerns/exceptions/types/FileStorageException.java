package com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types;

public class FileStorageException extends RuntimeException {
    public FileStorageException(String message) {
        super(message);
    }

    public FileStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
