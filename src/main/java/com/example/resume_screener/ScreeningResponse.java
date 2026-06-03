package com.example.resume_screener;

import java.util.*;


public class ScreeningResponse {

    private int matchScore;
    private String verdict;
    private List<String> strengths;
    private List<String> gaps;
    private String suggestions;    
    private List<String> interviewQuestions;

    public ScreeningResponse(int matchScore, String verdict, List<String> strengths, List<String> gaps, String suggestions, List<String> interviewQuestions)
    {
        this.matchScore = matchScore;
        this.verdict = verdict;
        this.strengths = strengths;
        this.suggestions = suggestions;
        this.interviewQuestions = interviewQuestions;
    }

    public int getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(int matchScore) {
        this.matchScore = matchScore;
    }

    public String getVerdict() {
        return verdict;
    }

    public void setVerdict(String verdict) {
        this.verdict = verdict;
    }

    public List<String> getStrengths() {
        return strengths;
    }

    public void setStrengths(List<String> strengths) {
        this.strengths = strengths;
    }

    public List<String> getGaps() {
        return gaps;
    }

    public void setGaps(List<String> gaps) {
        this.gaps = gaps;
    }

    public String getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(String suggestions) {
        this.suggestions = suggestions;
    }

    public List<String> getInterviewQuestions() {
        return interviewQuestions;
    }

    public void setInterviewQuestions(List<String> interviewQuestions) {
        this.interviewQuestions = interviewQuestions;
    }

    


}
