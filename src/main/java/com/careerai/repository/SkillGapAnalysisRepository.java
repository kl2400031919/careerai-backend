
package com.careerai.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.careerai.entity.SkillGapAnalysis;

public interface SkillGapAnalysisRepository
        extends JpaRepository<SkillGapAnalysis, Long> {

    List<SkillGapAnalysis> findByUserId(Long userId);

    List<SkillGapAnalysis> findByResumeId(Long resumeId);

    // Delete skill gap records associated with a resume
    void deleteByResumeId(Long resumeId);
}
