
package com.careerai.controller;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.careerai.dto.ResumeResponse;
import com.careerai.entity.Resume;
import com.careerai.service.ResumeService;

@RestController
@RequestMapping("/api/resumes")
@CrossOrigin(origins = "http://localhost:5173")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    // Upload resume
    @PostMapping(
        value = "/upload/{userId}",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResumeResponse uploadResume(
            @PathVariable Long userId,
            @RequestParam("file") MultipartFile file)
            throws IOException {

        Resume resume = resumeService.uploadResume(userId, file);

        return new ResumeResponse(resume);
    }

    // Get all resumes of a student
    @GetMapping("/{userId}")
    public List<ResumeResponse> getResumes(
            @PathVariable Long userId) {

        return resumeService.getResumes(userId)
                .stream()
                .map(ResumeResponse::new)
                .collect(Collectors.toList());
    }

    // Extract text from uploaded resume
    @GetMapping("/{resumeId}/extract")
    public String extractResumeText(
            @PathVariable Long resumeId) throws IOException {

        return resumeService.extractResumeText(resumeId);
    }

    // Delete uploaded resume
    @DeleteMapping("/{resumeId}/{userId}")
    public String deleteResume(
            @PathVariable Long resumeId,
            @PathVariable Long userId) throws IOException {

        resumeService.deleteResume(resumeId, userId);

        return "Resume deleted successfully!";
    }
}
