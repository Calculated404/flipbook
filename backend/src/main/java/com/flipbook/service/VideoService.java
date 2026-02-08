package com.flipbook.service;

import com.flipbook.exception.InvalidFileException;
import com.flipbook.exception.ProcessingException;
import com.flipbook.exception.ResourceNotFoundException;
import com.flipbook.model.Video;
import com.flipbook.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class VideoService {
    
    private final VideoRepository videoRepository;
    
    @Value("${flipbook.storage.videos-path}")
    private String videosPath;
    
    @Value("${flipbook.ffmpeg.ffprobe-path}")
    private String ffprobePath;
    
    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList(
        "video/mp4",
        "video/quicktime",
        "video/x-msvideo"
    );
    
    private static final long MAX_FILE_SIZE = 100L * 1024 * 1024; // 100MB
    
    public Video uploadVideo(MultipartFile file) {
        validateFile(file);
        
        String sanitizedFilename = sanitizeFilename(file.getOriginalFilename());
        String uniqueFilename = UUID.randomUUID() + "_" + sanitizedFilename;
        Path storagePath = Paths.get(videosPath, uniqueFilename);
        
        try {
            // Ensure storage directory exists
            Files.createDirectories(storagePath.getParent());
            
            // Save file
            Files.copy(file.getInputStream(), storagePath, StandardCopyOption.REPLACE_EXISTING);
            
            // Extract duration
            BigDecimal duration = extractDuration(storagePath);
            
            // Create video entity
            Video video = Video.builder()
                .originalFilename(sanitizedFilename)
                .storagePath(storagePath.toString())
                .mimeType(file.getContentType())
                .fileSize(file.getSize())
                .durationSeconds(duration)
                .build();
            
            return videoRepository.save(video);
            
        } catch (IOException e) {
            log.error("Failed to save video file", e);
            throw new ProcessingException("Failed to save video file", e);
        }
    }
    
    public Video getVideo(Long id) {
        return videoRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
    }
    
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("File is empty");
        }
        
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidFileException("File size exceeds maximum allowed size of 100MB");
        }
        
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType)) {
            throw new InvalidFileException("Invalid file type. Allowed types: mp4, mov, avi");
        }
    }
    
    private String sanitizeFilename(String filename) {
        if (filename == null) {
            return "video";
        }
        
        // Remove path components to prevent path traversal
        String baseName = Paths.get(filename).getFileName().toString();
        
        // Remove or replace dangerous characters
        return baseName.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
    
    private BigDecimal extractDuration(Path videoPath) {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                ffprobePath,
                "-v", "error",
                "-show_entries", "format=duration",
                "-of", "default=noprint_wrappers=1:nokey=1",
                videoPath.toString()
            );
            
            Process process = pb.start();
            
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String durationStr = reader.readLine();
                
                int exitCode = process.waitFor();
                if (exitCode != 0) {
                    log.warn("ffprobe exited with code {}", exitCode);
                    return null;
                }
                
                if (durationStr != null && !durationStr.isEmpty()) {
                    return new BigDecimal(durationStr);
                }
            }
            
            return null;
            
        } catch (Exception e) {
            log.error("Failed to extract video duration", e);
            return null;
        }
    }
}
