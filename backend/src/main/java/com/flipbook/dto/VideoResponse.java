package com.flipbook.dto;

import com.flipbook.model.Job;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoResponse {
    private Long id;
    private String originalFilename;
    private String mimeType;
    private Long fileSize;
    private BigDecimal durationSeconds;
    private String uploadedAt;
    private String streamUrl;
}
