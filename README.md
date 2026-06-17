# BFHL REST API

> D.Y.Patil Campus Hiring (June 2026) — Mixed Array Processing API

## Overview

A production-ready Spring Boot 3.x REST API that accepts a mixed JSON array and returns fully categorized, analyzed data including number classification, alphabet extraction, frequency analysis, vowel/consonant counting, and statistical summaries.

---

## Technology Stack

| Technology          | Version  |
|---------------------|----------|
| Java                | 21       |
| Spring Boot         | 3.2.5    |
| Maven               | 3.9+     |
| Lombok              | 1.18.32  |
| SpringDoc OpenAPI   | 2.5.0    |
| JUnit 5             | Bundled  |
| Mockito             | Bundled  |
| JaCoCo              | 0.8.11   |

---

## Project Structure

```
src/main/java/com/dypatil/bfhl/
├── BfhlApplication.java           # Application entry point
├── config/
│   ├── AsyncConfig.java           # Thread pool for large payloads
│   └── OpenApiConfig.java         # Swagger / OpenAPI configuration
├── constants/
│   └── AppConstants.java          # Application-wide constants
├── controller/
│   └── BfhlController.java        # POST /bfhl endpoint
├── dto/
│   ├── BfhlRequest.java           # Request DTO
│   ├── BfhlResponse.java          # Response DTO (all fields)
│   ├── SummaryDto.java            # Summary nested object
│   └── ErrorResponse.java         # Error response envelope
├── exception/
│   ├── BfhlProcessingException.java
│   └── GlobalExceptionHandler.java # @ControllerAdvice
├── model/
│   └── ProcessingResult.java      # Internal domain model
├── service/
│   ├── BfhlService.java           # Service interface
│   └── impl/
│       └── BfhlServiceImpl.java   # Processing implementation
└── util/
    ├── InputClassifier.java       # Token classification & extraction
    └── NumberUtils.java           # Numeric helpers (odd/even/parse)
```

---

## API Endpoint

### `POST /bfhl`

**Headers:**
```
Content-Type: application/json
X-Request-Id: REQ-1001   (optional)
```

**Request Body:**
```json
{
  "data": ["A", "1", "22", "$", "B", "7"]
}
```

**Response:**
```json
{
  "is_success": true,
  "request_id": "REQ-1001",
  "odd_numbers": ["1", "7"],
  "even_numbers": ["22"],
  "alphabets": ["A", "B"],
  "special_characters": ["$"],
  "sum": "30",
  "largest_number": "22",
  "smallest_number": "1",
  "alphabet_count": 2,
  "number_count": 3,
  "special_character_count": 1,
  "contains_duplicates": false,
  "alphabet_frequency": { "A": 1, "B": 1 },
  "unique_element_count": 6,
  "sorted_numbers": ["1", "7", "22"],
  "vowel_count": 1,
  "consonant_count": 1,
  "longest_alphabetic_value": "B",
  "shortest_alphabetic_value": "A",
  "processing_time_ms": 12,
  "summary": {
    "total_elements_received": 6,
    "valid_elements_processed": 6,
    "invalid_elements_ignored": 0
  }
}
```

> For payloads exceeding **10,000 elements**, the response also includes a `correlation_id` field.

---

## Supported Input Types

| Input Type        | Example              | Behaviour                                              |
|-------------------|----------------------|--------------------------------------------------------|
| Integer           | `"1"`, `"22"`        | Classified as odd or even                              |
| Negative integer  | `"-10"`              | Classified as even (abs check for parity)              |
| Decimal           | `"25.5"`, `"-100.75"`| Included in sum/sort/min/max; NOT in odd/even lists    |
| Pure alphabet     | `"A"`, `"Test"`      | Individual chars added to alphabets list               |
| Alphanumeric mix  | `"A1B2"`, `"Test123"`| Digits extracted as a number; letters as alphabet      |
| Special character | `"$"`, `"#"`         | Added to special_characters list                       |
| Null              | `null`               | Ignored (counts as invalid)                            |
| Empty string      | `""`                 | Ignored (counts as invalid)                            |
| Whitespace only   | `"   "`              | Ignored (counts as invalid)                            |

---

## Running Locally

### Prerequisites
- Java 21
- Maven 3.9+

### Build & Run
```bash
# Build the project
mvn clean package -DskipTests

# Run the application
java -jar target/bfhl-api-1.0.0.jar
```

Or with Maven:
```bash
mvn spring-boot:run
```

The API will be available at: `http://localhost:8080`

---

## Running Tests

```bash
# Run all tests
mvn test

# Run tests with coverage report
mvn verify

# View coverage report
open target/site/jacoco/index.html
```

---

## Swagger UI

After starting the application, visit:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/api-docs

---

## Deployment on Render

### Step 1: Create a Render Account
Sign up at [https://render.com](https://render.com)

### Step 2: Push to GitHub
```bash
git init
git add .
git commit -m "Initial commit: BFHL REST API"
git remote add origin https://github.com/YOUR_USERNAME/bfhl-api.git
git push -u origin main
```

### Step 3: Create a New Web Service on Render
1. Log into Render → **New +** → **Web Service**
2. Connect your GitHub repository
3. Configure the service:

| Field            | Value                              |
|------------------|------------------------------------|
| Name             | `bfhl-api`                         |
| Environment      | `Java`                             |
| Build Command    | `mvn clean package -DskipTests`    |
| Start Command    | `java -jar target/bfhl-api-1.0.0.jar` |
| Instance Type    | Free (or Starter for production)   |

### Step 4: Set Environment Variables (Optional)
In Render's dashboard under **Environment**:
```
SERVER_PORT=8080
SPRING_APPLICATION_NAME=bfhl-api
```

### Step 5: Deploy
Click **Create Web Service** — Render will build and deploy automatically.

Your live URL will be: `https://bfhl-api.onrender.com/bfhl`

### Step 6: Verify
```bash
curl -X POST https://bfhl-api.onrender.com/bfhl \
  -H "Content-Type: application/json" \
  -H "X-Request-Id: REQ-001" \
  -d '{"data": ["A", "1", "22", "$", "B", "7"]}'
```

---

## Error Responses

All errors return structured JSON — stack traces are never exposed:

```json
{
  "is_success": false,
  "status": 400,
  "error": "Bad Request",
  "message": "data field must not be null",
  "validation_errors": ["data field must not be null"],
  "timestamp": "2026-06-17T10:30:00",
  "path": "/bfhl"
}
```

---

## Performance

- Handles up to **100,000 elements** efficiently using streaming and single-pass processing
- Payloads exceeding **10,000 elements** automatically route through the async executor pool
- A `correlation_id` is returned for large payloads

---

## License

MIT
