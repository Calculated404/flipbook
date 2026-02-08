package com.flipbook.controller;

import com.flipbook.dto.VideoResponse;
import com.flipbook.model.Video;
import com.flipbook.service.VideoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class VideoController {
    
    private final VideoService videoService;
    
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VideoResponse> uploadVideo(@RequestParam("file") MultipartFile file) {
        log.info("Uploading video: {}", file.getOriginalFilename());
        
        Video video = videoService.uploadVideo(file);
        
        VideoResponse response = VideoResponse.builder()
            .id(video.getId())
            .originalFilename(video.getOriginalFilename())
            .mimeType(video.getMimeType())
            .fileSize(video.getFileSize())
            .durationSeconds(video.getDurationSeconds())
            .uploadedAt(video.getUploadedAt().toString())
            .streamUrl("/api/videos/" + video.getId() + "/stream")
            .build();
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<VideoResponse> getVideo(@PathVariable Long id) {
        Video video = videoService.getVideo(id);
        
        VideoResponse response = VideoResponse.builder()
            .id(video.getId())
            .originalFilename(video.getOriginalFilename())
            .mimeType(video.getMimeType())
            .fileSize(video.getFileSize())
            .durationSeconds(video.getDurationSeconds())
            .uploadedAt(video.getUploadedAt().toString())
            .streamUrl("/api/videos/" + video.getId() + "/stream")
            .build();
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}/stream")
    public ResponseEntity<Resource> streamVideo(@PathVariable Long id) {
        Video video = videoService.getVideo(id);
        Path videoPath = Paths.get(video.getStoragePath());
        Resource resource = new FileSystemResource(videoPath);
        
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(video.getMimeType()))
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + video.getOriginalFilename() + "\"")
            .body(resource);
    }
}
