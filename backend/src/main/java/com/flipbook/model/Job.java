package com.flipbook.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "jobs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Job {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "video_id", nullable = false)
    private Long videoId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JobStatus status;
    
    @Column(name = "frame_count", nullable = false)
    private Integer frameCount;
    
    @Column(name = "card_width_mm", nullable = false, precision = 10, scale = 2)
    private BigDecimal cardWidthMm;
    
    @Column(name = "card_height_mm", nullable = false, precision = 10, scale = 2)
    private BigDecimal cardHeightMm;
    
    @Column(name = "binding_margin_mm", nullable = false, precision = 10, scale = 2)
    private BigDecimal bindingMarginMm;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "paper_size", nullable = false, length = 20)
    private PaperSize paperSize;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (status == null) {
            status = JobStatus.PENDING;
        }
    }
    
    public enum JobStatus {
        PENDING,
        PROCESSING,
        COMPLETED,
        FAILED
    }
    
    public enum PaperSize {
        A4(210, 297),
        LETTER(215.9, 279.4);
        
        private final double widthMm;
        private final double heightMm;
        
        PaperSize(double widthMm, double heightMm) {
            this.widthMm = widthMm;
            this.heightMm = heightMm;
        }
        
        public double getWidthMm() {
            return widthMm;
        }
        
        public double getHeightMm() {
            return heightMm;
        }
    }
}
