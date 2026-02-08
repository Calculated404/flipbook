package com.flipbook.service;

import com.flipbook.exception.ProcessingException;
import com.flipbook.exception.ResourceNotFoundException;
import com.flipbook.model.Asset;
import com.flipbook.model.Job;
import com.flipbook.model.Video;
import com.flipbook.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobProcessingService {
    
    private final JobRepository jobRepository;
    private final VideoService videoService;
    private final FrameExtractionService frameExtractionService;
    private final PdfGenerationService pdfGenerationService;
    
    @Transactional
    public Job createAndProcessJob(Long videoId, Job job) {
        // Validate video exists
        Video video = videoService.getVideo(videoId);
        
        // Set video ID and save job
        job.setVideoId(videoId);
        job.setStatus(Job.JobStatus.PENDING);
        Job savedJob = jobRepository.save(job);
        
        // Process asynchronously (in a real app, this would be queued)
        processJob(savedJob, video);
        
        return savedJob;
    }
    
    public Job getJob(Long jobId) {
        return jobRepository.findById(jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));
    }
    
    private void processJob(Job job, Video video) {
        try {
            // Update status to processing
            job.setStatus(Job.JobStatus.PROCESSING);
            jobRepository.save(job);
            
            log.info("Starting job processing for job {}", job.getId());
            
            // Extract frames
            log.info("Extracting {} frames for job {}", job.getFrameCount(), job.getId());
            frameExtractionService.extractFrames(job, video);
            
            // Generate PDF
            log.info("Generating PDF for job {}", job.getId());
            pdfGenerationService.generatePdf(job);
            
            // Mark as completed
            job.setStatus(Job.JobStatus.COMPLETED);
            job.setCompletedAt(LocalDateTime.now());
            jobRepository.save(job);
            
            log.info("Job {} completed successfully", job.getId());
            
        } catch (Exception e) {
            log.error("Job {} failed", job.getId(), e);
            job.setStatus(Job.JobStatus.FAILED);
            job.setErrorMessage(e.getMessage());
            job.setCompletedAt(LocalDateTime.now());
            jobRepository.save(job);
            
            throw new ProcessingException("Job processing failed", e);
        }
    }
}
