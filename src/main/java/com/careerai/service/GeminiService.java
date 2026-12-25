
package com.careerai.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GeminiService {

    @Value("${google.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    private static final String API_URL =
    	    "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";
    public String analyzeResume(String resumeText, String targetRole) {

        String roleInstruction;

        if (targetRole == null || targetRole.isBlank()) {
            roleInstruction =
                "Identify the most suitable career roles for this candidate.";
        } else {
            roleInstruction =
                "Evaluate this resume specifically for the role: " + targetRole;
        }

        String prompt = """
            You are an expert career guidance assistant.

            Analyze the following resume.

            %s

            Resume:
            %s

            Return valid JSON containing:
            {
              "suggestedRoles": ["role 1", "role 2"],
              "resumeStrengths": ["strength 1", "strength 2"],
              "missingSkills": ["skill 1", "skill 2"],
              "improvements": ["improvement 1", "improvement 2"],
              "learningRoadmap": ["step 1", "step 2"],
              "overallFeedback": "Detailed feedback"
            }

            Important:
            - Do not invent qualifications or experience.
            - Clearly distinguish planned projects from completed projects.
            - Give realistic suggestions for a student or fresher.
            - Return JSON only.
            """.formatted(roleInstruction, resumeText);

        Map<String, Object> requestBody = Map.of(
            "contents", List.of(
                Map.of(
                    "parts", List.of(
                        Map.of("text", prompt)
                    )
                )
            ),
            "generationConfig", Map.of(
                "responseMimeType", "application/json",
                "maxOutputTokens", 2048
            )
        );

        Map<?, ?> response = restClient.post()
            .uri(API_URL)
            .header("x-goog-api-key", apiKey)
            .contentType(MediaType.APPLICATION_JSON)
            .body(requestBody)
            .retrieve()
            .body(Map.class);

        if (response == null) {
            throw new RuntimeException("Empty response from Gemini API");
        }

        List<?> candidates = (List<?>) response.get("candidates");

        if (candidates == null || candidates.isEmpty()) {
            throw new RuntimeException("Gemini returned no analysis");
        }

        Map<?, ?> candidate = (Map<?, ?>) candidates.get(0);
        Map<?, ?> content = (Map<?, ?>) candidate.get("content");
        List<?> parts = (List<?>) content.get("parts");
        Map<?, ?> firstPart = (Map<?, ?>) parts.get(0);

        return (String) firstPart.get("text");
    }

public String analyzeSkillGap(String resumeText, String targetRole) {

    String prompt = """
            You are an expert technical recruiter and career advisor.

            Analyze the following resume for the target job role.

            Target Role: %s

            Resume:
            %s

            Return ONLY valid JSON with these exact fields:

            {
              "matchedSkills": ["skill1", "skill2"],
              "missingSkills": ["skill3", "skill4"],
              "matchPercentage": 75,
              "recommendations": [
                "recommendation1",
                "recommendation2"
              ]
            }

            Instructions:
            1. Identify skills relevant to the target role.
            2. Include only skills supported by the resume as matched skills.
            3. Identify important missing skills for the target role.
            4. Calculate matchPercentage based on matched required skills.
            5. Keep recommendations practical for fresh graduates.
            6. Do not invent experience or qualifications.
            7. Return JSON only, without Markdown.
            """.formatted(targetRole, resumeText);

    Map<String, Object> requestBody = Map.of(
        "contents", List.of(
            Map.of(
                "parts", List.of(
                    Map.of("text", prompt)
                )
            )
        ),
        "generationConfig", Map.of(
            "responseMimeType", "application/json",
            "maxOutputTokens", 2048
        )
    );

    Map response = restClient.post()
            .uri(API_URL)
            .header("x-goog-api-key", apiKey)
            .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
            .body(requestBody)
            .retrieve()
            .body(Map.class);

    List candidates = (List) response.get("candidates");

    Map candidate = (Map) candidates.get(0);
    Map content = (Map) candidate.get("content");
    List parts = (List) content.get("parts");
    Map part = (Map) parts.get(0);

    return (String) part.get("text");
}

}