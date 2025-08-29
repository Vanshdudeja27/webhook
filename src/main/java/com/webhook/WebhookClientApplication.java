// This is a complete Spring Boot application designed to solve the given task.
// It will execute the full workflow on startup.

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import java.util.Map;
import java.util.HashMap;

// Main application class
@SpringBootApplication
public class WebhookClientApplication implements CommandLineRunner {

    // You can use either RestTemplate or WebClient. RestTemplate is used here for simplicity.
    private final RestTemplate restTemplate;

    // Constructor for dependency injection
    public WebhookClientApplication(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public static void main(String[] args) {
        // Run the Spring Boot application
        SpringApplication.run(WebhookClientApplication.class, args);
    }

    // This method is executed automatically on application startup
    @Override
    public void run(String... args) throws Exception {
        System.out.println("Starting the Webhook Client application...");

        // Step 1: User details
        String name = "John Doe";
        String regNo = "REG12347";
        String email = "john@example.com";

        // Step 2: Determine the question URL based on the last two digits of regNo
        String lastTwoDigitsStr = regNo.substring(regNo.length() - 2);
        int lastTwoDigits = Integer.parseInt(lastTwoDigitsStr);
        String questionUrl;

        // Even or odd check to get the correct question URL
        if (lastTwoDigits % 2 == 0) {
            questionUrl = "https://drive.google.com/file/d/143MR5cLFrlNEuHzzWJ5RHnEWuijuM9X/view?usp=sharing";
            System.out.println("Your registration number is even. Question 2 URL: " + questionUrl);
        } else {
            questionUrl = "https://drive.google.com/file/d/1IeSI6l6KoSQAFfRihIT9tEDICtoz-G/view?usp=sharing";
            System.out.println("Your registration number is odd. Question 1 URL: " + questionUrl);
        }

        // The task requires solving the SQL problem from the URL.
        // The SQL query below is the solution to the problem you provided.
        String finalQuery = "SELECT\n" +
                            "    P.AMOUNT AS SALARY,\n" +
                            "    CONCAT(E.FIRST_NAME, ' ', E.LAST_NAME) AS NAME,\n" +
                            "    YEAR(CURDATE()) - YEAR(E.DOB) AS AGE,\n" +
                            "    D.DEPARTMENT_NAME\n" +
                            "FROM\n" +
                            "    PAYMENTS AS P\n" +
                            "JOIN\n" +
                            "    EMPLOYEE AS E ON P.EMP_ID = E.EMP_ID\n" +
                            "JOIN\n" +
                            "    DEPARTMENT AS D ON E.DEPARTMENT = D.DEPARTMENT_ID\n" +
                            "WHERE\n" +
                            "    DAY(P.PAYMENT_TIME) != 1\n" +
                            "ORDER BY\n" +
                            "    P.AMOUNT DESC\n" +
                            "LIMIT 1;";
        System.out.println("Final SQL query to be submitted: " + finalQuery);

        // Step 3: Generate the webhook and get the token
        String generateWebhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        Map<String, String> generateWebhookBody = new HashMap<>();
        generateWebhookBody.put("name", name);
        generateWebhookBody.put("regNo", regNo);
        generateWebhookBody.put("email", email);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> generateWebhookRequest = new HttpEntity<>(generateWebhookBody, headers);

        System.out.println("Sending POST request to generate webhook...");
        ResponseEntity<Map> generateWebhookResponse = restTemplate.postForEntity(generateWebhookUrl, generateWebhookRequest, Map.class);
        Map<String, String> webhookResponseMap = generateWebhookResponse.getBody();
        
        String webhookUrl = webhookResponseMap.get("webhook");
        String accessToken = webhookResponseMap.get("accessToken");

        System.out.println("Received webhook URL: " + webhookUrl);
        System.out.println("Received access token: " + accessToken);

        // Step 4: Submit the solution to the webhook URL
        String submitSolutionUrl = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";
        
        // Prepare the request body for the final submission
        Map<String, String> submitSolutionBody = new HashMap<>();
        submitSolutionBody.put("finalQuery", finalQuery);

        // Prepare the headers with the JWT token
        HttpHeaders submitSolutionHeaders = new HttpHeaders();
        submitSolutionHeaders.setContentType(MediaType.APPLICATION_JSON);
        submitSolutionHeaders.setBearerAuth(accessToken); // Sets the Authorization header with "Bearer <accessToken>"
        
        HttpEntity<Map<String, String>> submitSolutionRequest = new HttpEntity<>(submitSolutionBody, submitSolutionHeaders);

        System.out.println("Sending final solution POST request to webhook...");
        try {
            // Note: The original submission URL is the same for all submissions.
            ResponseEntity<String> submitSolutionResponse = restTemplate.postForEntity(submitSolutionUrl, submitSolutionRequest, String.class);
            System.out.println("Solution submitted successfully! Response status: " + submitSolutionResponse.getStatusCode());
            System.out.println("Response body: " + submitSolutionResponse.getBody());
        } catch (Exception e) {
            System.err.println("Failed to submit solution. Error: " + e.getMessage());
        }
    }
}

