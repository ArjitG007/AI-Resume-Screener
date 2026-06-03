package com.example.resume_screener.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.resume_screener.ScreeningResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import dev.langchain4j.model.openai.OpenAiChatModel;

@Service
public class ScreeningService {

    private final OpenAiChatModel model;
    private final ObjectMapper objectMapper = new ObjectMapper();

        public ScreeningService(
            @Value("${groq.api.key}")   String apiKey,
            @Value("${groq.base.url}")  String baseUrl,
            @Value("${groq.model}")     String modelName) {
 
        this.model = OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelName)
                .temperature(0.2)   // low = more consistent, structured output
                .build();
    }
    
    public ScreeningResponse screen(String resumeText, String jobDescription)
    {
        String prompt = buildPrompt(resumeText, jobDescription);
        String rawResponse = model.generate(prompt);

        return parseResponse(rawResponse);

    }

    private String buildPrompt(String resume, String jd)
    {
        return """
                You are an expert technical recruiter. Analyze the resume against
                the job description and respond ONLY with a valid JSON object.
                No explanation, no markdown, no extra text — pure JSON only.
 
                JSON format to return:
                {
                  "matchScore": <integer 0-100>,
                  "verdict": "<one of: Strong Match | Good Match | Average Match | Weak Match>",
                  "strengths": ["<strength 1>", "<strength 2>", "<strength 3>"],
                  "gaps": ["<gap 1>", "<gap 2>"],
                  "suggestion": "<one sentence recruiter recommendation>",
                  "interviewQuestions": ["<question 1>", "<question 2>", "<question 3>"]
                }
 
                Rules:
                - matchScore 80-100 → Strong Match
                - matchScore 60-79  → Good Match
                - matchScore 40-59  → Average Match
                - matchScore 0-39   → Weak Match
                - strengths: list 3-5 specific matching points
                - gaps: list 2-4 missing skills or experience
                - suggestion: one clear action sentence for the recruiter
                - interviewQuestions: list 3-4 top interview questions related to the JD.

 
                === RESUME ===
                %s
 
                === JOB DESCRIPTION ===
                %s
                """.formatted(resume, jd);
    }

    private ScreeningResponse parseResponse(String raw) {
        try {
            // Strip markdown code fences if model adds them
            String cleaned = raw
                    .replaceAll("```json", "")
                    .replaceAll("```", "")
                    .trim();
 
            JsonNode node = objectMapper.readTree(cleaned);
 
            int score         = node.get("matchScore").asInt();
            String verdict    = node.get("verdict").asText();
            //String suggestion = node.get("suggestion").asText();
 
            List<String> strengths = new ArrayList<>();
            node.get("strengths").forEach(s -> strengths.add(s.asText()));
 
            List<String> gaps = new ArrayList<>();
            JsonNode gapsNode = node.has("gaps") ? node.get("gaps") : null;
            if (gapsNode != null && gapsNode.isArray()) {
                gapsNode.forEach(g -> gaps.add(g.asText()));
            }

            // Also handle both "suggestion" and "suggestions"
            String suggestion = node.has("suggestion")
                    ? node.get("suggestion").asText()
                    : node.has("suggestions")
                    ? node.get("suggestions").asText()
                    : "";

            List<String> interviewQuestions = new ArrayList<>();
            node.get("interviewQuestions").forEach(s -> interviewQuestions.add(s.asText()));        
 
            return new ScreeningResponse(score, verdict, strengths, gaps, suggestion,interviewQuestions);
            
 
        } catch (Exception e) {
            // If parsing fails, return a readable error response
            return new ScreeningResponse(
                    0,
                    "Parsing Error",
                    List.of("Could not parse LLM response."),
                    List.of("Raw response: " + raw),
                    "Please try again.",
                    List.of("Could not parse LLM response.")
            );
        }
    }
}
