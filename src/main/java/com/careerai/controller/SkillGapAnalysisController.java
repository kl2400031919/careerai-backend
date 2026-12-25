
package com.careerai.controller;

import java.io.IOException;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import com.careerai.dto.SkillGapAnalysisResponse;
import com.careerai.entity.SkillGapAnalysis;
import com.careerai.service.GeminiService;
import com.careerai.service.ResumeService;
import com.careerai.service.SkillGapAnalysisService;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/ai")
public class SkillGapAnalysisController {

    private final GeminiService geminiService;
    private final ResumeService resumeService;
    private final SkillGapAnalysisService skillGapService;
    private final ObjectMapper objectMapper;

    public SkillGapAnalysisController(
            GeminiService geminiService,
            ResumeService resumeService,
            SkillGapAnalysisService skillGapService,
            ObjectMapper objectMapper) {

        this.geminiService = geminiService;
        this.resumeService = resumeService;
        this.skillGapService = skillGapService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/skill-gap/{userId}/{resumeId}")
    public ResponseEntity<SkillGapAnalysisResponse> analyzeSkillGap(
            @PathVariable Long userId,
            @PathVariable Long resumeId,
            @RequestParam String targetRole) throws IOException {

        if (targetRole == null || targetRole.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        String resumeText =
                resumeService.extractResumeText(resumeId);

        String aiResponse =
                geminiService.analyzeSkillGap(resumeText, targetRole);

        JsonNode result = objectMapper.readTree(aiResponse);

        String matchedSkills = StreamSupport.stream(
                result.get("matchedSkills").spliterator(), false)
                .map(JsonNode::asText)
                .collect(Collectors.joining(", "));

        String missingSkills = StreamSupport.stream(
                result.get("missingSkills").spliterator(), false)
                .map(JsonNode::asText)
                .collect(Collectors.joining(", "));

        String recommendations = StreamSupport.stream(
                result.get("recommendations").spliterator(), false)
                .map(JsonNode::asText)
                .collect(Collectors.joining("; "));

        double matchPercentage =
                result.get("matchPercentage").asDouble();

        if (matchPercentage < 0 || matchPercentage > 100) {
            throw new IOException("Invalid match percentage from AI!");
        }

        SkillGapAnalysis saved =
                skillGapService.saveAnalysis(
                        userId,
                        resumeId,
                        targetRole,
                        matchPercentage,
                        matchedSkills,
                        missingSkills,
                        recommendations
                );

        SkillGapAnalysisResponse response =
                new SkillGapAnalysisResponse(
                        saved.getId(),
                        saved.getUser().getId(),
                        saved.getResume().getId(),
                        saved.getTargetRole(),
                        saved.getMatchPercentage(),
                        saved.getMatchedSkills(),
                        saved.getMissingSkills(),
                        saved.getRecommendations(),
                        saved.getAnalysisDate()
                );

        return ResponseEntity.ok(response);
    }

@GetMapping("/skill-gap/user/{userId}")
public ResponseEntity<List<SkillGapAnalysisResponse>> getAnalysesByUser(
        @PathVariable Long userId) {

    List<SkillGapAnalysisResponse> responses =
            skillGapService.getAnalysesByUser(userId)
                    .stream()
                    .map(this::convertToResponse)
                    .toList();

    return ResponseEntity.ok(responses);
}

@GetMapping("/skill-gap/resume/{resumeId}")
public ResponseEntity<List<SkillGapAnalysisResponse>> getAnalysesByResume(
        @PathVariable Long resumeId) {

    List<SkillGapAnalysisResponse> responses =
            skillGapService.getAnalysesByResume(resumeId)
                    .stream()
                    .map(this::convertToResponse)
                    .toList();

    return ResponseEntity.ok(responses);
}

private SkillGapAnalysisResponse convertToResponse(
        SkillGapAnalysis analysis) {

    return new SkillGapAnalysisResponse(
            analysis.getId(),
            analysis.getUser().getId(),
            analysis.getResume().getId(),
            analysis.getTargetRole(),
            analysis.getMatchPercentage(),
            analysis.getMatchedSkills(),
            analysis.getMissingSkills(),
            analysis.getRecommendations(),
            analysis.getAnalysisDate()
    );
}

}
