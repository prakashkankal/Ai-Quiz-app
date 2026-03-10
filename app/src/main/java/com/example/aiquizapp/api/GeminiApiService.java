package com.example.aiquizapp.api;

import com.example.aiquizapp.data.model.Question;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Service class for interacting with the Google Gemini API
 * to generate quiz questions. Uses OkHttp for HTTP requests
 * and org.json (built into Android) for JSON parsing.
 */
public class GeminiApiService {

    private static final String BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final String GENERATE_CONTENT_SUFFIX = ":generateContent";
    private static final String[] MODEL_PRIORITY = {"gemini-2.5-flash", "gemini-2.0-flash"};
    private static final int MAX_RETRIES_PER_MODEL = 3;
    private static final long INITIAL_RETRY_DELAY_MS = 1200L;
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient client;
    private final String apiKey;

    public GeminiApiService(String apiKey) {
        this.apiKey = apiKey;
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    /**
     * Callback interface for async quiz generation.
     */
    public interface QuizGenerationCallback {
        void onSuccess(List<Question> questions);
        void onError(String errorMessage);
    }

    /**
     * Build the prompt that tells Gemini exactly what format to return.
     */
    private String buildPrompt(String topic, String difficulty, int questionCount, String contextNotes) {
        String basePrompt = "Generate exactly " + questionCount + " multiple-choice quiz questions about \"" + topic + "\" " +
                "at " + difficulty + " difficulty level.\n\n";
                
        if (contextNotes != null && !contextNotes.trim().isEmpty()) {
            basePrompt += "IMPORTANT CONTEXT:\nPlease base the questions PRIMARILY on the following reference material/notes:\n" +
                          "\"\"\"\n" + contextNotes + "\n\"\"\"\n\n";
        }
                
        basePrompt += "IMPORTANT: Return ONLY a valid JSON array with no additional text, no markdown, no code fences.\n\n" +
                "Each question object must have exactly these fields:\n" +
                "- \"question\": the question text (string)\n" +
                "- \"optionA\": first option (string)\n" +
                "- \"optionB\": second option (string)\n" +
                "- \"optionC\": third option (string)\n" +
                "- \"optionD\": fourth option (string)\n" +
                "- \"correctOption\": the letter of the correct answer, one of \"A\", \"B\", \"C\", or \"D\" (string)\n" +
                "- \"explanation\": a brief explanation of why the correct answer is correct (string)\n\n" +
                "Example format:\n" +
                "[{\"question\":\"What is X?\",\"optionA\":\"...\",\"optionB\":\"...\",\"optionC\":\"...\",\"optionD\":\"...\",\"correctOption\":\"A\",\"explanation\":\"...\"}]\n\n" +
                "Make the questions educational, accurate, and varied. " +
                "Each question should have exactly one correct answer. " +
                "All four options should be plausible. " +
                "Return ONLY the JSON array, nothing else.";
                
        return basePrompt;
    }

    /**
     * Build the Gemini API request body JSON.
     */
    private String buildRequestBody(String prompt) throws JSONException {
        JSONObject requestBody = new JSONObject();

        JSONArray contents = new JSONArray();
        JSONObject content = new JSONObject();
        JSONArray parts = new JSONArray();
        JSONObject part = new JSONObject();

        part.put("text", prompt);
        parts.put(part);
        content.put("parts", parts);
        contents.put(content);

        requestBody.put("contents", contents);

        // Add generation config for more reliable output
        JSONObject generationConfig = new JSONObject();
        generationConfig.put("temperature", 0.7);
        generationConfig.put("maxOutputTokens", 8192);
        requestBody.put("generationConfig", generationConfig);

        return requestBody.toString();
    }

    /**
     * Synchronously generate quiz questions via Gemini API.
     * Must be called from a background thread.
     *
     * @param quizId      The ID of the quiz these questions belong to
     * @param topic       The topic to generate questions about
     * @param difficulty  The difficulty level
     * @param count       Number of questions to generate
     * @return List of Question objects
     * @throws IOException   if network request fails
     * @throws JSONException if JSON parsing fails
     */
    public List<Question> generateQuestions(long quizId, String topic,
                                            String difficulty, int count, String contextNotes)
            throws IOException, JSONException {

        String prompt = buildPrompt(topic, difficulty, count, contextNotes);
        String body = buildRequestBody(prompt);
        IOException lastException = null;

        for (String model : MODEL_PRIORITY) {
            for (int attempt = 1; attempt <= MAX_RETRIES_PER_MODEL; attempt++) {
                try {
                    return generateQuestionsForModel(quizId, body, model);
                } catch (GeminiApiException e) {
                    lastException = e;
                    if (!isRetryableStatusCode(e.statusCode) || attempt == MAX_RETRIES_PER_MODEL) {
                        break;
                    }
                    waitBeforeRetry(attempt);
                } catch (IOException e) {
                    lastException = e;
                    if (attempt == MAX_RETRIES_PER_MODEL) {
                        break;
                    }
                    waitBeforeRetry(attempt);
                }
            }
        }

        if (lastException != null) {
            throw lastException;
        }

        throw new IOException("Quiz generation failed. Please try again.");
    }

    private List<Question> generateQuestionsForModel(long quizId, String body, String model)
            throws IOException, JSONException {
        Request request = new Request.Builder()
                .url(BASE_URL + model + GENERATE_CONTENT_SUFFIX + "?key=" + apiKey)
                .post(RequestBody.create(body, JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "";
                String apiMessage = extractErrorMessage(errorBody);
                throw new GeminiApiException(response.code(),
                        buildStatusMessage(response.code(), apiMessage));
            }

            String responseBody = response.body() != null ? response.body().string() : "";
            return parseResponse(responseBody, quizId);
        }
    }

    private boolean isRetryableStatusCode(int statusCode) {
        return statusCode == 429 || statusCode == 503 || statusCode >= 500;
    }

    private void waitBeforeRetry(int attempt) throws IOException {
        long delayMs = INITIAL_RETRY_DELAY_MS * (1L << (attempt - 1));
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Retry interrupted", e);
        }
    }

    private String extractErrorMessage(String errorBody) {
        if (errorBody == null || errorBody.trim().isEmpty()) {
            return "Unknown error";
        }

        try {
            JSONObject root = new JSONObject(errorBody);
            JSONObject error = root.optJSONObject("error");
            if (error != null) {
                String message = error.optString("message", "").trim();
                if (!message.isEmpty()) {
                    return message;
                }
            }
        } catch (JSONException ignored) {
            // If parsing fails, fall back to the raw response body.
        }

        return truncate(errorBody.trim(), 250);
    }

    private String buildStatusMessage(int statusCode, String apiMessage) {
        switch (statusCode) {
            case 401:
            case 403:
                return "Authentication failed (" + statusCode + "). Check your Gemini API key in Settings.";
            case 429:
                return "Rate limit reached (429). Please wait a minute and try again.";
            case 503:
                return "Gemini is temporarily overloaded (503). Please try again in a moment.";
            default:
                if (statusCode >= 500) {
                    return "Gemini service is temporarily unavailable (" + statusCode + "). Please try again.";
                }
                return "API request failed (" + statusCode + "): " + apiMessage;
        }
    }

    private String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }

    private static class GeminiApiException extends IOException {
        final int statusCode;

        GeminiApiException(int statusCode, String message) {
            super(message);
            this.statusCode = statusCode;
        }
    }

    /**
     * Parse the Gemini API response and extract questions.
     */
    private List<Question> parseResponse(String responseBody, long quizId)
            throws JSONException {

        JSONObject responseJson = new JSONObject(responseBody);

        // Navigate: candidates[0].content.parts[0].text
        JSONArray candidates = responseJson.getJSONArray("candidates");
        JSONObject firstCandidate = candidates.getJSONObject(0);
        JSONObject content = firstCandidate.getJSONObject("content");
        JSONArray parts = content.getJSONArray("parts");
        String text = parts.getJSONObject(0).getString("text");

        // Clean up: remove any markdown code fences if present
        text = text.trim();
        if (text.startsWith("```json")) {
            text = text.substring(7);
        } else if (text.startsWith("```")) {
            text = text.substring(3);
        }
        if (text.endsWith("```")) {
            text = text.substring(0, text.length() - 3);
        }
        text = text.trim();

        // Parse the JSON array of questions
        JSONArray questionsArray = new JSONArray(text);
        List<Question> questions = new ArrayList<>();

        for (int i = 0; i < questionsArray.length(); i++) {
            JSONObject qObj = questionsArray.getJSONObject(i);

            Question question = new Question(
                    quizId,
                    i + 1, // questionNumber (1-based)
                    qObj.getString("question"),
                    qObj.getString("optionA"),
                    qObj.getString("optionB"),
                    qObj.getString("optionC"),
                    qObj.getString("optionD"),
                    qObj.getString("correctOption"),
                    qObj.optString("explanation", "")
            );

            questions.add(question);
        }

        return questions;
    }
}
