package com.summaryai.pdfsummarizer.service;

import com.summaryai.pdfsummarizer.model.Summary;
import com.summaryai.pdfsummarizer.model.Summary.SourceType;
import com.summaryai.pdfsummarizer.repository.SummaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SummaryService {
    
    private final SummaryRepository repository;
    private final PdfExtractorService pdfExtractorService;
    private final OpenAiService openAiService;

    public Summary summarizeFromPdf(MultipartFile file, String title) throws IOException {
        String extractedText = pdfExtractorService.extractText(file);
        String summaryText = openAiService.summarize(extractedText);

        String resolvedTitle = (title != null && !title.isBlank())
            ? title
            : file.getOriginalFilename();

        return repository.save(
            Summary.builder()
                .title(resolvedTitle)
                .originalText(extractedText)
                .summaryText(summaryText)
                .sourceType(SourceType.PDF)
                .build()
        );
    }

    public Summary summarizeFromText(String text, String title) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("The text cannot be empty.");
        }

        String summaryText = openAiService.summarize(text);

        String resolvedTitle = (title != null && !title.isBlank())
            ? title
            : "Text - " + text.substring(0, Math.min(40, text.length())) + "...";

        return repository.save(
            Summary.builder()
                .title(resolvedTitle)
                .originalText(text)
                .summaryText(summaryText)
                .sourceType(SourceType.TEXT)
                .build()
        );
    }

    public List<Summary> findAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public Summary findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Summary not found with id: " + id));
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}