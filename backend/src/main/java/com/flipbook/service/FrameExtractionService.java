package com.flipbook.service;

import com.flipbook.exception.ProcessingException;
import com.flipbook.model.Asset;
import com.flipbook.model.Job;
import com.flipbook.model.Video;
import com.flipbook.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FrameExtractionService {
    
    private final AssetRepository assetRepository;
    
    @Value("${flipbook.storage.frames-path}")
    private String framesPath;
    
    @Value("${flipbook.storage.thumbnails-path}")
    private String thumbnailsPath;
    
    @Value("${flipbook.ffmpeg.ffmpeg-path}")
    private String ffmpegPath;
    
    @Value("${flipbook.processing.target-dpi}")
    private int targetDpi;
    
    @Value("${flipbook.processing.thumbnail-width}")
    private int thumbnailWidth;
    
    public List<Asset> extractFrames(Job job, Video video) {
        if (video.getDurationSeconds() == null) {
            throw new ProcessingException("Video duration is not available");
        }
        
        try {
            // Create output directories
            Path jobFramesDir = Paths.get(framesPath, String.valueOf(job.getId()));
            Path jobThumbnailsDir = Paths.get(thumbnailsPath, String.valueOf(job.getId()));
            Files.createDirectories(jobFramesDir);
            Files.createDirectories(jobThumbnailsDir);
            
            List<Asset> assets = new ArrayList<>();
            
            // Calculate timestamps for evenly-spaced frames
            List<BigDecimal> timestamps = calculateFrameTimestamps(
                video.getDurationSeconds(),
                job.getFrameCount()
            );
            
            // Calculate target dimensions for print quality
            int widthPx = mmToPixels(job.getCardWidthMm(), targetDpi);
            int heightPx = mmToPixels(job.getCardHeightMm(), targetDpi);
            
            // Extract each frame
            for (int i = 0; i < timestamps.size(); i++) {
                BigDecimal timestamp = timestamps.get(i);
                int sequenceNumber = i + 1;
                
                String frameName = String.format("frame_%03d.png", sequenceNumber);
                String thumbnailName = String.format("thumb_%03d.png", sequenceNumber);
                
                Path framePath = jobFramesDir.resolve(frameName);
                Path thumbnailPath = jobThumbnailsDir.resolve(thumbnailName);
                
                // Extract high-res frame
                extractFrame(video.getStoragePath(), timestamp, framePath, widthPx, heightPx);
                
                // Create thumbnail
                createThumbnail(framePath, thumbnailPath);
                
                // Save frame asset
                Asset frameAsset = Asset.builder()
                    .jobId(job.getId())
                    .assetType(Asset.AssetType.FRAME)
                    .storagePath(framePath.toString())
                    .sequenceNumber(sequenceNumber)
                    .build();
                assets.add(assetRepository.save(frameAsset));
                
                // Save thumbnail asset
                Asset thumbnailAsset = Asset.builder()
                    .jobId(job.getId())
                    .assetType(Asset.AssetType.THUMBNAIL)
                    .storagePath(thumbnailPath.toString())
                    .sequenceNumber(sequenceNumber)
                    .build();
                assets.add(assetRepository.save(thumbnailAsset));
                
                log.debug("Extracted frame {}/{} at timestamp {}", sequenceNumber, timestamps.size(), timestamp);
            }
            
            return assets;
            
        } catch (IOException e) {
            log.error("Failed to extract frames", e);
            throw new ProcessingException("Failed to extract frames", e);
        }
    }
    
    List<BigDecimal> calculateFrameTimestamps(BigDecimal duration, int frameCount) {
        List<BigDecimal> timestamps = new ArrayList<>();
        
        if (frameCount == 1) {
            timestamps.add(duration.divide(BigDecimal.valueOf(2), 3, RoundingMode.HALF_UP));
            return timestamps;
        }
        
        // Distribute frames evenly across the video duration
        // Start slightly after beginning and end slightly before end to avoid black frames
        BigDecimal margin = duration.multiply(BigDecimal.valueOf(0.02)); // 2% margin
        BigDecimal effectiveStart = margin;
        BigDecimal effectiveEnd = duration.subtract(margin);
        BigDecimal effectiveDuration = effectiveEnd.subtract(effectiveStart);
        
        BigDecimal interval = effectiveDuration.divide(
            BigDecimal.valueOf(frameCount - 1),
            3,
            RoundingMode.HALF_UP
        );
        
        for (int i = 0; i < frameCount; i++) {
            BigDecimal timestamp = effectiveStart.add(
                interval.multiply(BigDecimal.valueOf(i))
            );
            timestamps.add(timestamp);
        }
        
        return timestamps;
    }
    
    private void extractFrame(String videoPath, BigDecimal timestamp, Path outputPath, int width, int height) 
            throws IOException {
        
        ProcessBuilder pb = new ProcessBuilder(
            ffmpegPath,
            "-ss", timestamp.toString(),
            "-i", videoPath,
            "-vframes", "1",
            "-vf", String.format("scale=%d:%d:force_original_aspect_ratio=decrease,pad=%d:%d:(ow-iw)/2:(oh-ih)/2:black", 
                width, height, width, height),
            "-y",
            outputPath.toString()
        );
        
        executeProcess(pb, "extract frame");
    }
    
    private void createThumbnail(Path sourcePath, Path thumbnailPath) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(
            ffmpegPath,
            "-i", sourcePath.toString(),
            "-vf", String.format("scale=%d:-1", thumbnailWidth),
            "-y",
            thumbnailPath.toString()
        );
        
        executeProcess(pb, "create thumbnail");
    }
    
    private void executeProcess(ProcessBuilder pb, String operation) throws IOException {
        try {
            Process process = pb.start();
            
            // Capture error output
            StringBuilder errorOutput = new StringBuilder();
            try (BufferedReader errorReader = new BufferedReader(
                    new InputStreamReader(process.getErrorStream()))) {
                String line;
                while ((line = errorReader.readLine()) != null) {
                    errorOutput.append(line).append("\n");
                }
            }
            
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                log.error("FFmpeg failed to {}: {}", operation, errorOutput);
                throw new ProcessingException("FFmpeg failed to " + operation);
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ProcessingException("Process interrupted while trying to " + operation, e);
        }
    }
    
    private int mmToPixels(BigDecimal mm, int dpi) {
        // Convert mm to inches, then to pixels
        BigDecimal inches = mm.divide(BigDecimal.valueOf(25.4), 3, RoundingMode.HALF_UP);
        return inches.multiply(BigDecimal.valueOf(dpi)).intValue();
    }
}
