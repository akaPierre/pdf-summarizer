package com.summaryai.pdfsummarizer.controller;

import com.summaryai.pdfsummarizer.model.Summary;
import com.summaryai.pdfsummarizer.service.SummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class SummaryController {

    private final SummaryService summaryService;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/summarize/pdf")
    public String summarizePdf(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "title", required = false) String title,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            if (file == null || file.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Please upload a valid PDF file.");
                return "redirect:/";
            }

            Summary summary = summaryService.summarizeFromPdf(file, title);
            model.addAttribute("summary", summary);

            return "result";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error processing PDF file.");
            return "redirect:/";
        }
    }

    @PostMapping("/summarize/text")
    public String summarizeText(
            @RequestParam("text") String text,
            @RequestParam(value = "title", required = false) String title,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            if (text == null || text.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Text cannot be empty.");
                return "redirect:/";
            }

            Summary summary = summaryService.summarizeFromText(text, title);
            model.addAttribute("summary", summary);

            return "result";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error processing text.");
            return "redirect:/";
        }
    }

    @GetMapping("/history")
    public String history(Model model) {
        model.addAttribute("summaries", summaryService.findAll());
        return "history";
    }

    @GetMapping("/summary/{id}")
    public String viewSummary(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            Summary summary = summaryService.findById(id);
            model.addAttribute("summary", summary);

            return "result";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Summary not found.");
            return "redirect:/history";
        }
    }

    @PostMapping("/summary/{id}/delete")
    public String deleteSummary(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            summaryService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Summary successfully deleted.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting summary.");
        }

        return "redirect:/history";
    }
}