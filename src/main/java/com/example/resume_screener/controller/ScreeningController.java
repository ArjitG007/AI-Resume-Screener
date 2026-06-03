package com.example.resume_screener.controller;


import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.resume_screener.ResumeParser;
import com.example.resume_screener.ScreeningResponse;
import com.example.resume_screener.service.ScreeningService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")   // allows Postman / any frontend to call this
public class ScreeningController {

    private final ResumeParser resumeParser;
    private final ScreeningService screeningService;

     public ScreeningController(ScreeningService screeningService,ResumeParser resumeParser) {
        this.screeningService = screeningService;
        this.resumeParser     = resumeParser;
    }
    
    @GetMapping("/health")
    public String health()
    {
        return "Running!";
    }

    @PostMapping("/screen")
    public ResponseEntity<?> screenWithPDF(@RequestParam("resume") MultipartFile resume,
            @RequestParam("jobDescription") String jobDescription) 
    {
        try {
            if (jobDescription == null || jobDescription.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Job description cannot be empty."));
            }
 
            String resumeText        = resumeParser.extractText(resume);
            ScreeningResponse result = screeningService.screen(resumeText, jobDescription);
 
            return ResponseEntity.ok(result);
 
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Something went wrong: " + e.getMessage()));
        }
    }

    @PostMapping("/screen/text")
    public ResponseEntity<?> screenWithText(
            @RequestBody Map<String, String> body) {
 
        try {
            String resumeText      = body.get("resumeText");
            String jobDescription  = body.get("jobDescription");
 
            if (resumeText == null || resumeText.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "resumeText cannot be empty."));
            }
            if (jobDescription == null || jobDescription.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "jobDescription cannot be empty."));
            }
 
            ScreeningResponse result = screeningService.screen(resumeText, jobDescription);
            return ResponseEntity.ok(result);
 
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Something went wrong: " + e.getMessage()));
        }
    }
    

}
