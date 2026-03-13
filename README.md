# AI Code Review Tool

An AI-powered code review web application built with **Spring Boot** and **OpenAI GPT-4o**. Paste any code snippet, select a language, and receive structured feedback covering security, performance, code quality, and concrete improvement suggestions.

---

## Screenshots

> _Add screenshots here after running the application._

| Input Panel | Review Results |
|-------------|---------------|
| _(screenshot)_ | _(screenshot)_ |

---

## Tech Stack

| Layer       | Technology                          |
|-------------|-------------------------------------|
| Backend     | Java 17, Spring Boot 3.2, Maven     |
| AI          | OpenAI GPT-4o via REST API          |
| Frontend    | Thymeleaf, Vanilla JavaScript, CSS  |
| Container   | Docker (multi-stage build)          |

---

## Features

- Supports 14 programming languages (Java, Python, JS, TS, Go, Rust, C++, C#, PHP, Ruby, Swift, Kotlin, SQL, Shell)
- Structured AI review covering:
  - **Security vulnerabilities**
  - **Performance issues**
  - **Code quality & best practices**
  - **Suggested improvements with examples**
- REST API (`POST /api/review`, `GET /api/health`)
- Keyboard shortcut: `Ctrl+Enter` to submit review
- Dark-mode UI, no external CSS frameworks

---

## Prerequisites

- Java 17+
- Maven 3.8+
- An [OpenAI API key](https://platform.openai.com/api-keys) with GPT-4o access

---

## Running Locally

### 1. Set the OpenAI API Key

**macOS / Linux:**
```bash
export OPENAI_API_KEY=sk-your-api-key-here
```

**Windows (Command Prompt):**
```cmd
set OPENAI_API_KEY=sk-your-api-key-here
```

**Windows (PowerShell):**
```powershell
$env:OPENAI_API_KEY="sk-your-api-key-here"
```

### 2. Run with Maven

```bash
mvn spring-boot:run
```

### 3. Open in browser

```
http://localhost:8080
```

---

## REST API

### POST `/api/review`

Submit code for review.

**Request:**
```json
{
  "code": "public void login(String user, String pass) { ... }",
  "language": "Java"
}
```

**Response (success):**
```json
{
  "success": true,
  "review": "1) Security Issues\n...",
  "language": "Java",
  "processingTimeMs": 3241
}
```

**Response (error):**
```json
{
  "success": false,
  "error": "Invalid OpenAI API key."
}
```

### GET `/api/health`

```json
{
  "status": "UP",
  "service": "AI Code Review Tool",
  "version": "1.0.0"
}
```

---

## Running with Docker

### Build the image:
```bash
docker build -t ai-code-review .
```

### Run the container:
```bash
docker run -p 8080:8080 -e OPENAI_API_KEY=sk-your-api-key-here ai-code-review
```

Open `http://localhost:8080`.

---

## Configuration

All config lives in `src/main/resources/application.properties`.

| Property | Default | Description |
|----------|---------|-------------|
| `openai.api.key` | `${OPENAI_API_KEY}` | API key (set via env var) |
| `openai.model` | `gpt-4o` | OpenAI model to use |
| `openai.api.url` | OpenAI endpoint | Can be overridden for proxies |
| `server.port` | `8080` | HTTP port |

> **Security note:** Never hardcode your API key. Always use the `OPENAI_API_KEY` environment variable.

---

## Project Structure

```
src/
  main/
    java/com/codereview/
      controller/
        CodeReviewController.java   # Serves the web UI (/)
        ApiController.java          # REST endpoints (/api/*)
      service/
        AIReviewService.java        # OpenAI integration logic
      model/
        ReviewRequest.java          # Request DTO
        ReviewResponse.java         # Response DTO
      config/
        OpenAIConfig.java           # OpenAI bean config
      CodeReviewApplication.java    # Spring Boot entry point
    resources/
      templates/
        index.html                  # Thymeleaf UI template
      application.properties        # App configuration
pom.xml
Dockerfile
README.md
.gitignore
```

---

## License

MIT
