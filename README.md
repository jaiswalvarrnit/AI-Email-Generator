# Email Writer

Email Writer is a Spring Boot application that generates AI-powered email responses using the Google Gemini API. It is designed to help users quickly craft professional email replies, including job application responses, with customizable tone and meta information.

## Features
- Generate email responses using AI (Google Gemini API)
- Customizable response tone
- Special handling for job opportunity emails (auto-fills meta information)
- REST API endpoint for integration

## Project Structure
```
├── src/
│   ├── main/
│   │   ├── java/com/email/writer/
│   │   │   ├── EmailWriterApplication.java
│   │   │   ├── controller/EmailGeneratorController.java
│   │   │   ├── entity/EmailRequest.java
│   │   │   └── service/EmailGeneratorService.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/email/writer/EmailWriterApplicationTests.java
├── pom.xml
```

## Prerequisites
- Java 17 or higher
- Maven 3.6+
- Internet connection (for Gemini API)

## Setup Instructions

1. **Clone the repository**
   ```sh
   git clone <repository-url>
   cd email-writer
   ```

2. **Configure API Keys**
   - Edit `src/main/resources/application.properties` and set your Gemini API key:
     ```properties
     gemini.api.url=https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent
     gemini.api.key=YOUR_GEMINI_API_KEY
     ```

3. **Build the project**
   ```sh
   mvn clean install
   ```

4. **Run the application**
   ```sh
   mvn spring-boot:run
   ```
   The application will start on `http://localhost:8080` by default.

## API Usage

### Generate Email Response
- **Endpoint:** `POST /api/email/generateEmail`
- **Request Body:**
  ```json
  {
    "emailBody": "<The email content you want to reply to>",
    "requestTone": "<Tone of the response, e.g., Formal, Friendly>"
  }
  ```
- **Response:**
  - Returns the generated email response as plain text.

#### Example Request
```sh
curl -X POST http://localhost:8080/api/email/generateEmail \
  -H "Content-Type: application/json" \
  -d '{
    "emailBody": "We have a job opportunity for you...",
    "requestTone": "Formal"
  }'
```

## Configuration
- All configuration is managed in `src/main/resources/application.properties`.
- Update the Gemini API URL and key as needed.

## Meta Information for Job Applications
When the email body contains keywords like "job" or "opportunity", the response will auto-fill with the following meta information:
- Total Experience: 2.9 years
- Relevant Experience: 2.9 years (Java, Spring Boot, React, Azure, Kafka, SQL)
- Current CTC: 
- Expected CTC: 
- Notice Period:
- Current Company: Societe Generale
- Current Location: Bengaluru

## Testing
- To run tests:
  ```sh
  mvn test
  ```

## Dependencies
- Spring Boot (Web, WebFlux)
- Google GenAI Java SDK
- Jackson (for JSON processing)
- Lombok (optional, for code generation)

## License
This project is for demonstration purposes. Please update with your license as needed.

---

Feel free to contribute or raise issues for improvements!

