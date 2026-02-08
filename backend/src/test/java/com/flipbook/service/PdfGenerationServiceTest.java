package com.flipbook.service;

import com.flipbook.model.Job;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PdfGenerationServiceTest {
    
    @Autowired
    private PdfGenerationService pdfGenerationService;
    
    @Test
    void testCalculateOptimalLayout_3x2_FitsA4() {
        // Card size: 50x75mm should fit 3x2 on A4
        PdfGenerationService.GridLayout layout = pdfGenerationService.calculateOptimalLayout(
            50, 75, 5, Job.PaperSize.A4
        );
        
        assertEquals(2, layout.rows);
        assertEquals(3, layout.cols);
    }
    
    @Test
    void testCalculateOptimalLayout_2x3_FitsA4() {
        // Card size: 60x90mm should fit 2x3 on A4
        PdfGenerationService.GridLayout layout = pdfGenerationService.calculateOptimalLayout(
            60, 90, 5, Job.PaperSize.A4
        );
        
        assertEquals(3, layout.rows);
        assertEquals(2, layout.cols);
    }
    
    @Test
    void testCalculateOptimalLayout_1x6_FitsA4() {
        // Card size: 30x180mm should fit 1x6 on A4
        PdfGenerationService.GridLayout layout = pdfGenerationService.calculateOptimalLayout(
            30, 180, 5, Job.PaperSize.A4
        );
        
        assertTrue((layout.rows == 1 && layout.cols == 6) || (layout.rows == 6 && layout.cols == 1));
    }
    
    @Test
    void testCalculateOptimalLayout_Letter() {
        // Test with Letter paper size
        PdfGenerationService.GridLayout layout = pdfGenerationService.calculateOptimalLayout(
            50, 75, 5, Job.PaperSize.LETTER
        );
        
        assertNotNull(layout);
        assertEquals(6, layout.rows * layout.cols);
    }
}
