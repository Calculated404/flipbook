package com.flipbook.service;

import com.flipbook.exception.ProcessingException;
import com.flipbook.model.Asset;
import com.flipbook.model.Job;
import com.flipbook.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PdfGenerationService {
    
    private final AssetRepository assetRepository;
    
    @Value("${flipbook.storage.pdfs-path}")
    private String pdfsPath;
    
    @Value("${flipbook.pdf.crop-mark-length-mm}")
    private double cropMarkLengthMm;
    
    private static final double MM_TO_POINTS = 2.83465; // PDF points per mm
    private static final int CARDS_PER_SHEET = 6;
    private static final double MARGIN_MM = 10; // Page margin
    private static final double GUTTER_MM = 5; // Space between cards
    
    public Asset generatePdf(Job job) {
        try {
            // Get all frames for this job
            List<Asset> frames = assetRepository.findByJobIdAndAssetTypeOrderBySequenceNumber(
                job.getId(),
                Asset.AssetType.FRAME
            );
            
            if (frames.isEmpty()) {
                throw new ProcessingException("No frames found for job");
            }
            
            // Create output directory
            Path pdfDir = Paths.get(pdfsPath);
            Files.createDirectories(pdfDir);
            
            String pdfFilename = String.format("flipbook_%d.pdf", job.getId());
            Path pdfPath = pdfDir.resolve(pdfFilename);
            
            // Generate PDF
            try (PDDocument document = new PDDocument()) {
                
                // Determine optimal grid layout
                GridLayout layout = calculateOptimalLayout(
                    job.getCardWidthMm().doubleValue(),
                    job.getCardHeightMm().doubleValue(),
                    job.getBindingMarginMm().doubleValue(),
                    job.getPaperSize()
                );
                
                log.info("Using {}x{} grid layout for job {}", layout.rows, layout.cols, job.getId());
                
                // Process frames in batches of 6
                for (int batchStart = 0; batchStart < frames.size(); batchStart += CARDS_PER_SHEET) {
                    int batchEnd = Math.min(batchStart + CARDS_PER_SHEET, frames.size());
                    List<Asset> batchFrames = frames.subList(batchStart, batchEnd);
                    
                    addPageWithFrames(document, batchFrames, job, layout);
                }
                
                document.save(pdfPath.toFile());
            }
            
            // Save PDF asset
            Asset pdfAsset = Asset.builder()
                .jobId(job.getId())
                .assetType(Asset.AssetType.PDF)
                .storagePath(pdfPath.toString())
                .build();
            
            return assetRepository.save(pdfAsset);
            
        } catch (IOException e) {
            log.error("Failed to generate PDF", e);
            throw new ProcessingException("Failed to generate PDF", e);
        }
    }
    
    private void addPageWithFrames(PDDocument document, List<Asset> frames, Job job, GridLayout layout) 
            throws IOException {
        
        PDPage page = new PDPage(layout.pageSize);
        document.addPage(page);
        
        try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
            
            double cardWidthPt = job.getCardWidthMm().doubleValue() * MM_TO_POINTS;
            double cardHeightPt = job.getCardHeightMm().doubleValue() * MM_TO_POINTS;
            double bindingMarginPt = job.getBindingMarginMm().doubleValue() * MM_TO_POINTS;
            
            // Draw each frame
            for (int i = 0; i < frames.size(); i++) {
                Asset frame = frames.get(i);
                
                // Calculate position in grid
                int row = i / layout.cols;
                int col = i % layout.cols;
                
                double x = layout.startX + (col * (cardWidthPt + layout.gutterPt));
                double y = layout.startY - (row * (cardHeightPt + layout.gutterPt)) - cardHeightPt;
                
                // Draw crop marks
                drawCropMarks(contentStream, x, y, cardWidthPt, cardHeightPt);
                
                // Draw frame image (with binding margin consideration)
                PDImageXObject image = PDImageXObject.createFromFile(frame.getStoragePath(), document);
                
                double imageX = x + bindingMarginPt;
                double imageY = y;
                double imageWidth = cardWidthPt - bindingMarginPt;
                double imageHeight = cardHeightPt;
                
                // Maintain aspect ratio
                double imageAspect = (double) image.getWidth() / image.getHeight();
                double targetAspect = imageWidth / imageHeight;
                
                if (imageAspect > targetAspect) {
                    // Image is wider - fit to width
                    double scaledHeight = imageWidth / imageAspect;
                    imageY += (imageHeight - scaledHeight) / 2;
                    imageHeight = scaledHeight;
                } else {
                    // Image is taller - fit to height
                    double scaledWidth = imageHeight * imageAspect;
                    imageX += (imageWidth - scaledWidth) / 2;
                    imageWidth = scaledWidth;
                }
                
                contentStream.drawImage(image, (float) imageX, (float) imageY, 
                    (float) imageWidth, (float) imageHeight);
                
                // Draw sequence number
                drawSequenceNumber(contentStream, frame.getSequenceNumber(), x, y, cardWidthPt, cardHeightPt);
            }
        }
    }
    
    private void drawCropMarks(PDPageContentStream contentStream, double x, double y, 
                               double width, double height) throws IOException {
        
        double markLength = cropMarkLengthMm * MM_TO_POINTS;
        double offset = 1 * MM_TO_POINTS; // Small offset from corner
        
        contentStream.setLineWidth(0.5f);
        contentStream.setStrokingColor(0, 0, 0);
        
        // Top-left corner
        contentStream.moveTo((float) (x - offset), (float) (y + height));
        contentStream.lineTo((float) (x - offset - markLength), (float) (y + height));
        contentStream.stroke();
        
        contentStream.moveTo((float) x, (float) (y + height + offset));
        contentStream.lineTo((float) x, (float) (y + height + offset + markLength));
        contentStream.stroke();
        
        // Top-right corner
        contentStream.moveTo((float) (x + width + offset), (float) (y + height));
        contentStream.lineTo((float) (x + width + offset + markLength), (float) (y + height));
        contentStream.stroke();
        
        contentStream.moveTo((float) (x + width), (float) (y + height + offset));
        contentStream.lineTo((float) (x + width), (float) (y + height + offset + markLength));
        contentStream.stroke();
        
        // Bottom-left corner
        contentStream.moveTo((float) (x - offset), (float) y);
        contentStream.lineTo((float) (x - offset - markLength), (float) y);
        contentStream.stroke();
        
        contentStream.moveTo((float) x, (float) (y - offset));
        contentStream.lineTo((float) x, (float) (y - offset - markLength));
        contentStream.stroke();
        
        // Bottom-right corner
        contentStream.moveTo((float) (x + width + offset), (float) y);
        contentStream.lineTo((float) (x + width + offset + markLength), (float) y);
        contentStream.stroke();
        
        contentStream.moveTo((float) (x + width), (float) (y - offset));
        contentStream.lineTo((float) (x + width), (float) (y - offset - markLength));
        contentStream.stroke();
    }
    
    private void drawSequenceNumber(PDPageContentStream contentStream, int sequenceNumber,
                                    double x, double y, double width, double height) throws IOException {
        
        String text = String.valueOf(sequenceNumber);
        
        contentStream.beginText();
        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 8);
        contentStream.setNonStrokingColor(0.5f, 0.5f, 0.5f);
        contentStream.newLineAtOffset((float) (x + width - 15), (float) (y + 5));
        contentStream.showText(text);
        contentStream.endText();
    }
    
    GridLayout calculateOptimalLayout(double cardWidthMm, double cardHeightMm, 
                                     double bindingMarginMm, Job.PaperSize paperSize) {
        
        double paperWidthMm = paperSize.getWidthMm();
        double paperHeightMm = paperSize.getHeightMm();
        
        // Available space after margins
        double availableWidthMm = paperWidthMm - (2 * MARGIN_MM);
        double availableHeightMm = paperHeightMm - (2 * MARGIN_MM);
        
        // Try different grid configurations: 3x2, 2x3, 1x6, 6x1
        GridCandidate[] candidates = {
            new GridCandidate(3, 2),
            new GridCandidate(2, 3),
            new GridCandidate(1, 6),
            new GridCandidate(6, 1)
        };
        
        GridCandidate best = null;
        
        for (GridCandidate candidate : candidates) {
            double requiredWidth = (candidate.cols * cardWidthMm) + ((candidate.cols - 1) * GUTTER_MM);
            double requiredHeight = (candidate.rows * cardHeightMm) + ((candidate.rows - 1) * GUTTER_MM);
            
            if (requiredWidth <= availableWidthMm && requiredHeight <= availableHeightMm) {
                if (best == null || candidate.score() > best.score()) {
                    best = candidate;
                }
            }
        }
        
        if (best == null) {
            // Fallback to 2x3 if nothing fits (will be scaled down)
            best = new GridCandidate(2, 3);
            log.warn("No grid layout fits perfectly, using 2x3 as fallback");
        }
        
        PDRectangle pageSize = paperSize == Job.PaperSize.A4 ? PDRectangle.A4 : PDRectangle.LETTER;
        
        double startX = MARGIN_MM * MM_TO_POINTS;
        double startY = (paperHeightMm - MARGIN_MM) * MM_TO_POINTS;
        double gutterPt = GUTTER_MM * MM_TO_POINTS;
        
        return new GridLayout(best.rows, best.cols, pageSize, startX, startY, gutterPt);
    }
    
    private static class GridCandidate {
        int rows;
        int cols;
        
        GridCandidate(int rows, int cols) {
            this.rows = rows;
            this.cols = cols;
        }
        
        // Prefer more balanced grids (closer to square)
        double score() {
            double ratio = (double) Math.max(rows, cols) / Math.min(rows, cols);
            return 1.0 / ratio;
        }
    }
    
    static class GridLayout {
        int rows;
        int cols;
        PDRectangle pageSize;
        double startX;
        double startY;
        double gutterPt;
        
        GridLayout(int rows, int cols, PDRectangle pageSize, double startX, double startY, double gutterPt) {
            this.rows = rows;
            this.cols = cols;
            this.pageSize = pageSize;
            this.startX = startX;
            this.startY = startY;
            this.gutterPt = gutterPt;
        }
    }
}
