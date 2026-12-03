package com.udhayanidhi.careeragentmcp;

import java.util.List;
import java.util.Map;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class FitlyMatchTools {

    private final FitlyClient fitlyClient;

    public FitlyMatchTools(FitlyClient fitlyClient) {
        this.fitlyClient = fitlyClient;
    }

    @McpTool(name = "list_fitly_resumes",
             description = "Lists the resumes saved in the Fitly app, with their ID numbers.")
    public List<Map<String, Object>> listFitlyResumes() {
        return fitlyClient.listResumes();
    }

    @McpTool(name = "match_with_fitly",
             description = "Matches a saved resume with a saved job using the live Fitly app. Returns score, matched skills and missing skills.")
    public Map<String, Object> matchWithFitly(
            @McpToolParam(description = "ID of the resume saved in Fitly") long resumeId,
            @McpToolParam(description = "ID of the job saved in Fitly") long jobId) {
        return fitlyClient.match(resumeId, jobId);
    }

    @McpTool(name = "match_resume_with_job_text",
             description = "Saves a new job in Fitly from text, then matches it with a saved resume. Returns score, matched skills and missing skills.")
    public Map<String, Object> matchResumeWithJobText(
            @McpToolParam(description = "ID of the resume saved in Fitly (use list_fitly_resumes to find it)") long resumeId,
            @McpToolParam(description = "Job title, for example Java Developer") String title,
            @McpToolParam(description = "Company name") String company,
            @McpToolParam(description = "Full job description text") String description) {
        return fitlyClient.matchWithJobText(resumeId, title, company, description);
    }
}