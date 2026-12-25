
package com.careerai.dto;

import java.time.LocalDateTime;

public class SkillGapAnalysisResponse {

    private Long id;
    private Long userId;
    private Long resumeId;
    private String targetRole;
    private double matchPercentage;
    private String matchedSkills;
    private String missingSkills;
    private String recommendations;
    private LocalDateTime analysisDate;

    public SkillGapAnalysisResponse() {
    }

    public SkillGapAnalysisResponse(
            Long id,
            Long userId,
            Long resumeId,
            String targetRole,
            double matchPercentage,
            String matchedSkills,
            String missingSkills,
            String recommendations,
            LocalDateTime analysisDate) {

        this.id = id;
        this.userId = userId;
        this.resumeId = resumeId;
        this.targetRole = targetRole;
        this.matchPercentage = matchPercentage;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
        this.recommendations = recommendations;
        this.analysisDate = analysisDate;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getResumeId() {
        return resumeId;
    }

    public String getTargetRole() {
        return targetRole;
    }

    public double getMatchPercentage() {
        return matchPercentage;
    }

    public String getMatchedSkills() {
        return matchedSkills;
    }

    public String getMissingSkills() {
        return missingSkills;
    }

    public String getRecommendations() {
        return recommendations;
    }

    public LocalDateTime getAnalysisDate() {
        return analysisDate;
    }
}
