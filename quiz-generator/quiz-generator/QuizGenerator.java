import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONArray;
import org.json.JSONObject;

public class QuizGenerator {
    private static final String API_KEY = System.getenv("GEMINI_API_KEY");
    private static final String API_URL =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-latest:generateContent?key=" + API_KEY;

    public static void main(String[] args) throws Exception {
        String notes = "Binary search is an algorithm that finds the position of a target value "
                + "within a sorted array. It works by repeatedly dividing the search interval in half. "
                + "Time complexity is O(log n).";

        String prompt = "Generate 3 quiz questions with 4 options each and the correct answer, "
                + "based on this text. Respond ONLY in JSON as an array of objects with fields: "
                + "question, options (array of 4 strings), answer. No extra text, just the JSON array, "
                + "no markdown code fences. Text: " + notes;

        JSONObject part = new JSONObject().put("text", prompt);
        JSONObject content = new JSONObject().put("parts", new JSONArray().put(part));
        JSONObject body = new JSONObject().put("contents", new JSONArray().put(content));

        HttpClient client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .build();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            System.out.println("Error: " + response.body());
            return;
        }

        // Extract just the generated text from Gemini's response structure
        JSONObject responseJson = new JSONObject(response.body());
        String rawText = responseJson
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text");

        // Clean up in case the model wraps it in markdown code fences
        rawText = rawText.replace("```json", "").replace("```", "").trim();

        // Parse the quiz JSON and print it nicely
        JSONArray quiz = new JSONArray(rawText);

        System.out.println("=== AI GENERATED QUIZ ===\n");
        for (int i = 0; i < quiz.length(); i++) {
            JSONObject q = quiz.getJSONObject(i);
            System.out.println((i + 1) + ". " + q.getString("question"));
            JSONArray options = q.getJSONArray("options");
            for (int j = 0; j < options.length(); j++) {
                System.out.println("   " + (char) ('A' + j) + ") " + options.getString(j));
            }
            System.out.println("   Answer: " + q.getString("answer"));
            System.out.println();
        }
    }
}