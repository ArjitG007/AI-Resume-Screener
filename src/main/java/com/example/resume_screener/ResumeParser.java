package com.example.resume_screener;

import java.io.IOException;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.apache.pdfbox.Loader;

@Component
public class ResumeParser {

    public String extractText(MultipartFile file) throws IOException {

    if (file == null || file.isEmpty()) {
        throw new IllegalArgumentException("Resume file is empty or missing.");
    }

    String filename = file.getOriginalFilename();
    if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
        throw new IllegalArgumentException("Only PDF files are supported.");
    }

    try (PDDocument document = Loader.loadPDF(file.getBytes())) {
        PDFTextStripper stripper = new PDFTextStripper();
        String text = stripper.getText(document).trim();

        if (text.isEmpty()) {
            throw new IllegalArgumentException(
                "Could not extract text from the PDF. " +
                "Make sure it is not a scanned image-only PDF."
            );
        }

        return text;
    }
}
}
