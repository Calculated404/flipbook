package com.flipbook.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
@Slf4j
public class StorageConfig {
    
    @Value("${flipbook.storage.videos-path}")
    private String videosPath;
    
    @Value("${flipbook.storage.frames-path}")
    private String framesPath;
    
    @Value("${flipbook.storage.thumbnails-path}")
    private String thumbnailsPath;
    
    @Value("${flipbook.storage.pdfs-path}")
    private String pdfsPath;
    
    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(videosPath));
            Files.createDirectories(Paths.get(framesPath));
            Files.createDirectories(Paths.get(thumbnailsPath));
            Files.createDirectories(Paths.get(pdfsPath));
            
            log.info("Storage directories initialized successfully");
        } catch (IOException e) {
            log.error("Failed to create storage directories", e);
            throw new RuntimeException("Failed to initialize storage", e);
        }
    }
}
