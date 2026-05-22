package com.bythanh.utils;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

public class ApiClient {
    private static final String BASE_URL = Profile.BASE_URL;

    public static String createThread() {
        try {
            Response response = RestAssured.given()
                    .baseUri(BASE_URL)
                    .contentType(ContentType.JSON)
                    .post("/api/assistants/threads");

            System.out.println("Create Thread Response Status: " + response.getStatusCode());
            String body = response.asString();
            System.out.println("Create Thread Response Body: " + body);

            if (response.getStatusCode() == 200 || response.getStatusCode() == 201) {
                return response.jsonPath().getString("threadId");
            }
        } catch (Exception e) {
            System.err.println("Failed to create thread via API: " + e.getMessage());
        }
        return null;
    }

    public static String sendMessage(String threadId, String content) {
        try {
            java.util.Map<String, Object> payload = new java.util.HashMap<>();
            payload.put("content", content);

            Response response = RestAssured.given()
                    .baseUri(BASE_URL)
                    .contentType(ContentType.JSON)
                    .body(payload)
                    .post("/api/assistants/threads/" + threadId + "/messages");

            System.out.println("Send Message Response Status: " + response.getStatusCode());
            return response.asString();
        } catch (Exception e) {
            System.err.println("Failed to send message via API: " + e.getMessage());
            return "";
        }
    }

    public static String getAnswer(String threadId, String content) {
        String rawResponse = sendMessage(threadId, content);
        if (rawResponse == null || rawResponse.isEmpty()) {
            return "";
        }

        String[] lines = rawResponse.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (line.contains("\"event\":\"thread.message.completed\"")) {
                try {
                    JsonPath jp = JsonPath.from(line);
                    String valueStr = jp.getString("data.content[0].text.value");
                    if (valueStr != null && !valueStr.isEmpty()) {
                        JsonPath innerJp = JsonPath.from(valueStr);
                        return innerJp.getString("answer");
                    }
                } catch (Exception e) {
                    System.err.println("Failed to parse thread.message.completed event: " + e.getMessage());
                }
            }
        }
        return "";
    }
}
