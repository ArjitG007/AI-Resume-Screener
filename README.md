# AI Resume Screener

An AI-powered REST API that screens resumes against job descriptions using
Spring Boot and Groq's Llama 3.3 model. Returns match score, strengths,
gaps, and suggested interview questions.

## Tech Stack

- Java 17 + Spring Boot 3.2
- Apache PDFBox (PDF text extraction)
- LangChain4j + Groq API (LLM integration)
- Llama 3.3 70B model

## API Endpoints

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/health` | Check service status |
| POST | `/api/screen` | Screen PDF resume against job description |
| POST | `/api/screen/text` | Screen plain text resume |

## Sample Response

```json
{
  "matchScore": 82,
  "verdict": "Strong Match",
  "strengths": [
    "Strong Java and Spring Boot experience",
    "REST API development directly relevant"
  ],
  "gaps": [
    "No cloud platform experience mentioned"
  ],
  "suggestions": "Recommend for technical interview.",
  "interviewQuestions": [
    "Walk us through how you designed REST APIs at your previous role.",
    "How would you optimize a slow SQL query?"
  ]
}
```

## Setup & Run Locally

**1. Clone the repo**
```bash
git clone https://github.com/ArjitG007/AI-Resume-Screener.git
cd AI-Resume-Screener
```

**2. Get a free Groq API key**

Go to console.groq.com → sign up free → create API key

**3. Configure the app**
```bash
cp src/main/resources/application-example.properties \
   src/main/resources/application.properties
```
Open `application.properties` and paste your Groq API key.

**4. Run**
```bash
./mvnw spring-boot:run
```

**5. Test**