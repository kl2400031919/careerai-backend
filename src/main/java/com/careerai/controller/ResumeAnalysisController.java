
package com.careerai.controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import java.io.IOException;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.careerai.service.GeminiService;
import com.careerai.service.ResumeService;
@CrossOrigin(origins = "http://localhost:5173")

@RestController
@RequestMapping("/api/ai")
public class ResumeAnalysisController {

    private final GeminiService geminiService;
    private final ResumeService resumeService;

    public ResumeAnalysisController(
            GeminiService geminiService,
            ResumeService resumeService) {

        this.geminiService = geminiService;
        this.resumeService = resumeService;
    }

    @PostMapping("/analyze-resume/{resumeId}")
    public ResponseEntity<String> analyzeResume(
            @PathVariable Long resumeId,
            @RequestParam(required = false) String targetRole)
            throws IOException {

        // Extract text from uploaded resume
        String resumeText =
                resumeService.extractResumeText(resumeId);

        // Send resume text to Gemini AI
        String analysis =
                geminiService.analyzeResume(resumeText, targetRole);

        // Return AI analysis
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(analysis);
    }
}
