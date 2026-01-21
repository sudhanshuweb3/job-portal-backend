package com.jobportal.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    
    /**
     * Store file and return the file path
     */
    String storeFile(MultipartFile file);
    
    /**
     * Delete file by path
     */
    void deleteFile(String filePath);
    
    /**
     * Get file by path (for future retrieval)
     */
    byte[] getFile(String filePath);
}
