
package com.careerai.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.careerai.entity.Resume;
import com.careerai.entity.SkillGapAnalysis;
import com.careerai.entity.User;
import com.careerai.repository.ResumeRepository;
import com.careerai.repository.SkillGapAnalysisRepository;
import com.careerai.repository.UserRepository;

@Service
public class SkillGapAnalysisService {

    private final SkillGapAnalysisRepository skillGapRepository;
    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;

    public SkillGapAnalysisService(
            SkillGapAnalysisRepository skillGapRepository,
            UserRepository userRepository,
            ResumeRepository resumeRepository) {

        this.skillGapRepository = skillGapRepository;
        this.userRepository = userRepository;
        this.resumeRepository = resumeRepository;
    }

    public SkillGapAnalysis saveAnalysis(
            Long userId,
            Long resumeId,
            String targetRole,
            double matchPercentage,
            String matchedSkills,
            String missingSkills,
            String recommendations) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found!"));

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() ->
                        new RuntimeException("Resume not found!"));

        if (!resume.getUser().getId().equals(userId)) {
            throw new RuntimeException(
                    "Resume does not belong to this user!");
        }

        SkillGapAnalysis analysis = new SkillGapAnalysis();

        analysis.setUser(user);
        analysis.setResume(resume);
        analysis.setTargetRole(targetRole);
        analysis.setMatchPercentage(matchPercentage);
        analysis.setMatchedSkills(matchedSkills);
        analysis.setMissingSkills(missingSkills);
        analysis.setRecommendations(recommendations);
        analysis.setAnalysisDate(LocalDateTime.now());

        return skillGapRepository.save(analysis);
    }

    public List<SkillGapAnalysis> getAnalysesByUser(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found!");
        }

        return skillGapRepository.findByUserId(userId);
    }

    public List<SkillGapAnalysis> getAnalysesByResume(Long resumeId) {

        if (!resumeRepository.existsById(resumeId)) {
            throw new RuntimeException("Resume not found!");
        }

        return skillGapRepository.findByResumeId(resumeId);
    }
}
