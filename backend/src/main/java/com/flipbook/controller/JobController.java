package com.flipbook.controller;

import com.flipbook.dto.CreateJobRequest;
import com.flipbook.dto.JobResponse;
import com.flipbook.model.Asset;
import com.flipbook.model.Job;
import com.flipbook.repository.AssetRepository;
import com.flipbook.service.JobProcessingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class JobController {
    
    private final JobProcessingService jobProcessingService;
    private final AssetRepository assetRepository;
    
    @PostMapping("/videos/{videoId}/jobs")
    public ResponseEntity<JobResponse> createJob(
            @PathVariable Long videoId,
            @Valid @RequestBody CreateJobRequest request) {
        
        log.info("Creating job for video {} with {} frames", videoId, request.getFrameCount());
        
        Job job = Job.builder()
            .frameCount(request.getFrameCount())
            .cardWidthMm(request.getCardWidthMm())
            .cardHeightMm(request.getCardHeightMm())
            .bindingMarginMm(request.getBindingMarginMm())
            .paperSize(request.getPaperSize())
            .build();
        
        Job createdJob = jobProcessingService.createAndProcessJob(videoId, job);
        
        JobResponse response = buildJobResponse(createdJob);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/jobs/{id}")
    public ResponseEntity<JobResponse> getJob(@PathVariable Long id) {
        Job job = jobProcessingService.getJob(id);
        JobResponse response = buildJobResponse(job);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/jobs/{id}/pdf")
    public ResponseEntity<Resource> downloadPdf(@PathVariable Long id) {
        Job job = jobProcessingService.getJob(id);
        
        Asset pdfAsset = assetRepository.findByJobIdAndAssetType(id, Asset.AssetType.PDF)
            .orElseThrow(() -> new RuntimeException("PDF not found for job"));
        
        Path pdfPath = Paths.get(pdfAsset.getStoragePath());
        Resource resource = new FileSystemResource(pdfPath);
        
        String filename = String.format("flipbook_%d.pdf", id);
        
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
            .body(resource);
    }
    
    @GetMapping("/jobs/{id}/frames")
    public ResponseEntity<List<JobResponse.FrameInfo>> getFrames(@PathVariable Long id) {
        List<Asset> thumbnails = assetRepository.findByJobIdAndAssetTypeOrderBySequenceNumber(
            id, Asset.AssetType.THUMBNAIL
        );
        
        List<Asset> frames = assetRepository.findByJobIdAndAssetTypeOrderBySequenceNumber(
            id, Asset.AssetType.FRAME
        );
        
        List<JobResponse.FrameInfo> frameInfos = thumbnails.stream()
            .map(thumb -> {
                Asset frame = frames.stream()
                    .filter(f -> f.getSequenceNumber().equals(thumb.getSequenceNumber()))
                    .findFirst()
                    .orElse(null);
                
                return JobResponse.FrameInfo.builder()
                    .sequenceNumber(thumb.getSequenceNumber())
                    .thumbnailUrl("/api/assets/" + thumb.getId())
                    .frameUrl(frame != null ? "/api/assets/" + frame.getId() : null)
                    .build();
            })
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(frameInfos);
    }
    
    @GetMapping("/assets/{id}")
    public ResponseEntity<Resource> getAsset(@PathVariable Long id) {
        Asset asset = assetRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Asset not found"));
        
        Path assetPath = Paths.get(asset.getStoragePath());
        Resource resource = new FileSystemResource(assetPath);
        
        return ResponseEntity.ok()
            .contentType(MediaType.IMAGE_PNG)
            .body(resource);
    }
    
    private JobResponse buildJobResponse(Job job) {
        JobResponse.JobResponseBuilder builder = JobResponse.builder()
            .id(job.getId())
            .videoId(job.getVideoId())
            .status(job.getStatus())
            .frameCount(job.getFrameCount())
            .cardWidthMm(job.getCardWidthMm())
            .cardHeightMm(job.getCardHeightMm())
            .bindingMarginMm(job.getBindingMarginMm())
            .paperSize(job.getPaperSize())
            .createdAt(job.getCreatedAt().toString())
            .errorMessage(job.getErrorMessage());
        
        if (job.getCompletedAt() != null) {
            builder.completedAt(job.getCompletedAt().toString());
        }
        
        if (job.getStatus() == Job.JobStatus.COMPLETED) {
            builder.pdfDownloadUrl("/api/jobs/" + job.getId() + "/pdf");
            
            List<Asset> thumbnails = assetRepository.findByJobIdAndAssetTypeOrderBySequenceNumber(
                job.getId(), Asset.AssetType.THUMBNAIL
            );
            
            List<Asset> frames = assetRepository.findByJobIdAndAssetTypeOrderBySequenceNumber(
                job.getId(), Asset.AssetType.FRAME
            );
            
            List<JobResponse.FrameInfo> frameInfos = thumbnails.stream()
                .map(thumb -> {
                    Asset frame = frames.stream()
                        .filter(f -> f.getSequenceNumber().equals(thumb.getSequenceNumber()))
                        .findFirst()
                        .orElse(null);
                    
                    return JobResponse.FrameInfo.builder()
                        .sequenceNumber(thumb.getSequenceNumber())
                        .thumbnailUrl("/api/assets/" + thumb.getId())
                        .frameUrl(frame != null ? "/api/assets/" + frame.getId() : null)
                        .build();
                })
                .collect(Collectors.toList());
            
            builder.frames(frameInfos);
        }
        
        return builder.build();
    }
}
