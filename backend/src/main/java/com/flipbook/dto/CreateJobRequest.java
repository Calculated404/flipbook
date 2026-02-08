package com.flipbook.dto;

import com.flipbook.model.Job;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateJobRequest {
    
    @NotNull(message = "Frame count is required")
    @Min(value = 10, message = "Frame count must be at least 10")
    @Max(value = 200, message = "Frame count must not exceed 200")
    private Integer frameCount;
    
    @NotNull(message = "Card width is required")
    @DecimalMin(value = "10.0", message = "Card width must be at least 10mm")
    @DecimalMax(value = "200.0", message = "Card width must not exceed 200mm")
    private BigDecimal cardWidthMm;
    
    @NotNull(message = "Card height is required")
    @DecimalMin(value = "10.0", message = "Card height must be at least 10mm")
    @DecimalMax(value = "200.0", message = "Card height must not exceed 200mm")
    private BigDecimal cardHeightMm;
    
    @NotNull(message = "Binding margin is required")
    @DecimalMin(value = "0.0", message = "Binding margin must be non-negative")
    @DecimalMax(value = "50.0", message = "Binding margin must not exceed 50mm")
    private BigDecimal bindingMarginMm;
    
    @NotNull(message = "Paper size is required")
    private Job.PaperSize paperSize;
}
