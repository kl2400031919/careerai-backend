
package com.careerai.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import com.careerai.entity.Resume;
import com.careerai.entity.User;
import com.careerai.repository.ResumeRepository;
import com.careerai.repository.UserRepository;
import com.careerai.repository.SkillGapAnalysisRepository;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final PdfTextExtractionService pdfTextExtractionService;
    private final SkillGapAnalysisRepository skillGapAnalysisRepository;

    private final Path uploadDirectory =
            Paths.get("uploads", "resumes")
                 .toAbsolutePath().normalize();

    public ResumeService(
            ResumeRepository resumeRepository,
            UserRepository userRepository,
            PdfTextExtractionService pdfTextExtractionService,
            SkillGapAnalysisRepository skillGapAnalysisRepository) {

        this.resumeRepository = resumeRepository;
        this.userRepository = userRepository;
        this.pdfTextExtractionService = pdfTextExtractionService;
        this.skillGapAnalysisRepository = skillGapAnalysisRepository;
    }

    // Upload resume
    public Resume uploadResume(
            Long userId, MultipartFile file) throws IOException {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new RuntimeException("User not found!"));

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please select a PDF file!");
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null ||
                !originalFileName.toLowerCase().endsWith(".pdf")) {
            throw new RuntimeException("Only PDF files are allowed!");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new RuntimeException("File size must be below 5 MB!");
        }

        Files.createDirectories(uploadDirectory);

        String storedFileName =
                UUID.randomUUID().toString() + ".pdf";

        Path filePath = uploadDirectory.resolve(storedFileName);

        Files.copy(file.getInputStream(), filePath);

        Resume resume = new Resume();

        resume.setFileName(originalFileName);
        resume.setFilePath(filePath.toString());
        resume.setUploadDate(LocalDateTime.now());
        resume.setUser(user);

        return resumeRepository.save(resume);
    }

    // Get all resumes uploaded by a student
    public List<Resume> getResumes(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found!");
        }

        return resumeRepository.findByUserId(userId);
    }

    // Extract text from uploaded resume
    public String extractResumeText(Long resumeId) throws IOException {

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() ->
                    new RuntimeException("Resume not found!"));

        return pdfTextExtractionService.extractText(
                resume.getFilePath());
    }

    // Delete resume and associated skill gap analysis
    @Transactional(rollbackFor = Exception.class)
    public void deleteResume(
            Long resumeId, Long userId) throws IOException {

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() ->
                    new RuntimeException("Resume not found!"));

        if (resume.getUser() == null ||
                !resume.getUser().getId().equals(userId)) {
            throw new RuntimeException(
                    "You are not authorized to delete this resume!");
        }

        Path filePath = Paths.get(resume.getFilePath())
                .toAbsolutePath().normalize();

        if (!filePath.startsWith(uploadDirectory)) {
            throw new IOException("Invalid resume file path!");
        }

        // Delete associated skill gap analysis records first
        skillGapAnalysisRepository.deleteByResumeId(resumeId);
        skillGapAnalysisRepository.flush();

        // Delete resume database record
        resumeRepository.delete(resume);
        resumeRepository.flush();

        // Delete physical PDF after database deletes are executed
        Files.deleteIfExists(filePath);
    }
}
