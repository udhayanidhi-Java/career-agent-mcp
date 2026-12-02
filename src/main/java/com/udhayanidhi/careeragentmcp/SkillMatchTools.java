package com.udhayanidhi.careeragentmcp;

import java.util.LinkedHashSet;
import java.util.Set;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class SkillMatchTools {

    @McpTool(name = "match_skills",
             description = "Compare resume skills with job skills and return a match percentage, matched skills and missing skills")
    public String matchSkills(
            @McpToolParam(description = "Comma-separated skills from the resume", required = true) String resumeSkills,
            @McpToolParam(description = "Comma-separated skills required by the job", required = true) String jobSkills) {

        Set<String> resume = toSet(resumeSkills);
        Set<String> job = toSet(jobSkills);

        if (job.isEmpty()) {
            return "Please give at least one job skill.";
        }

        Set<String> matched = new LinkedHashSet<>(job);
        matched.retainAll(resume);

        Set<String> missing = new LinkedHashSet<>(job);
        missing.removeAll(resume);

        int percent = matched.size() * 100 / job.size();

        return "Match: " + percent + "%\nMatched: " + matched + "\nMissing: " + missing;
    }

    private Set<String> toSet(String text) {
        Set<String> result = new LinkedHashSet<>();
        if (text == null) {
            return result;
        }
        for (String part : text.split(",")) {
            String skill = part.trim().toLowerCase();
            if (!skill.isEmpty()) {
                result.add(skill);
            }
        }
        return result;
    }
}