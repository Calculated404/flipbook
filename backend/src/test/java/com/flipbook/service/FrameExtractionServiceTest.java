package com.flipbook.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FrameExtractionServiceTest {
    
    private final FrameExtractionService service = new FrameExtractionService(null);
    
    @Test
    void testCalculateFrameTimestamps_SingleFrame() {
        List<BigDecimal> timestamps = service.calculateFrameTimestamps(
            BigDecimal.valueOf(10.0), 1
        );
        
        assertEquals(1, timestamps.size());
        assertEquals(5.0, timestamps.get(0).doubleValue(), 0.1);
    }
    
    @Test
    void testCalculateFrameTimestamps_MultipleFrames() {
        List<BigDecimal> timestamps = service.calculateFrameTimestamps(
            BigDecimal.valueOf(10.0), 5
        );
        
        assertEquals(5, timestamps.size());
        assertTrue(timestamps.get(0).doubleValue() > 0);
        assertTrue(timestamps.get(4).doubleValue() < 10.0);
    }
    
    @Test
    void testCalculateFrameTimestamps_EvenDistribution() {
        List<BigDecimal> timestamps = service.calculateFrameTimestamps(
            BigDecimal.valueOf(100.0), 10
        );
        
        assertEquals(10, timestamps.size());
        
        // Check that frames are roughly evenly distributed
        for (int i = 1; i < timestamps.size(); i++) {
            BigDecimal diff = timestamps.get(i).subtract(timestamps.get(i - 1));
            assertTrue(diff.doubleValue() > 9 && diff.doubleValue() < 12);
        }
    }
}
