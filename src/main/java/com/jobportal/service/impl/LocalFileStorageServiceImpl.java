package com.jobportal.service.impl;

import com.jobportal.exception.BadRequestException;
import com.jobportal.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class LocalFileStorageServiceImpl implements FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Value("${file.allowed-extensions}")
    private String allowedExtensions;

    @Override
    public String storeFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("Cannot upload empty file");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new BadRequestException("File name is missing");
        }

        // Validate file extension
        String fileExtension = getFileExtension(originalFilename);
        if (!isValidExtension(fileExtension)) {
            throw new BadRequestException("Invalid file type. Allowed types: " + allowedExtensions);
        }

        // Generate unique filename
        String uniqueFilename = UUID.randomUUID().toString() + "." + fileExtension;
        Path targetLocation = Paths.get(uploadDir).resolve(uniqueFilename);

        try {
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return uniqueFilename;
        } catch (IOException ex) {
            throw new BadRequestException("Failed to store file: " + ex.getMessage());
        }
    }

    @Override
    public void deleteFile(String filePath) {
        try {
            Path path = Paths.get(uploadDir).resolve(filePath);
            Files.deleteIfExists(path);
        } catch (IOException ex) {
            // Log error but don't throw exception
        }
    }

    @Override
    public byte[] getFile(String filePath) {
        try {
            Path path = Paths.get(uploadDir).resolve(filePath);
            return Files.readAllBytes(path);
        } catch (IOException ex) {
            throw new BadRequestException("Failed to read file: " + ex.getMessage());
        }
    }

    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1).toLowerCase();
    }

    private boolean isValidExtension(String extension) {
        String[] allowed = allowedExtensions.split(",");
        for (String ext : allowed) {
            if (ext.trim().equalsIgnoreCase(extension)) {
                return true;
            }
        }
        return false;
    }
}
