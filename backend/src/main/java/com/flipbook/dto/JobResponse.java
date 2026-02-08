package com.flipbook.dto;

import com.flipbook.model.Job;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobResponse {
    private Long id;
    private Long videoId;
    private Job.JobStatus status;
    private Integer frameCount;
    private BigDecimal cardWidthMm;
    private BigDecimal cardHeightMm;
    private BigDecimal bindingMarginMm;
    private Job.PaperSize paperSize;
    private String createdAt;
    private String completedAt;
    private String errorMessage;
    private String pdfDownloadUrl;
    private List<FrameInfo> frames;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FrameInfo {
        private Integer sequenceNumber;
        private String thumbnailUrl;
        private String frameUrl;
    }
}
