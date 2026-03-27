package com.summaryai.pdfsummarizer.dto;

import lombok.Data;

@Data
public class SummaryRequestDto {
    
    private String title;
    private String pastedText;
    private String sourceType;
}