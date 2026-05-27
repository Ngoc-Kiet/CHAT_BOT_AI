package com.bythanh.utils;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

public class ApiClient {
    private static final String BASE_URL = Profile.BASE_URL;

    // static {
    //     try {
    //         boolean hasIPv6 = false;
    //         java.util.Enumeration<java.net.NetworkInterface> interfaces = java.net.NetworkInterface.getNetworkInterfaces();
    //         while (interfaces.hasMoreElements()) {
    //             java.net.NetworkInterface iface = interfaces.nextElement();
    //             if (iface.isLoopback() || !iface.isUp()) continue;
    //             java.util.Enumeration<java.net.InetAddress> addresses = iface.getInetAddresses();
    //             while (addresses.hasMoreElements()) {
    //                 java.net.InetAddress addr = addresses.nextElement();
    //                 if (addr instanceof java.net.Inet6Address && !addr.isLinkLocalAddress() && !addr.isLoopbackAddress()) {
    //                     hasIPv6 = true;
    //                     break;
    //                 }
    //             }
    //             if (hasIPv6) break;
    //         }
    //         if (hasIPv6) {
    //             System.setProperty("java.net.preferIPv6Addresses", "true");
    //             //System.out.println("ApiClient: IPv6 connection is supported. Forcing JVM to prefer IPv6 to bypass IPv4 rate limit.");
    //         } else {
    //             System.out.println("ApiClient: No global IPv6 address detected. Using IPv4.");
    //         }
    //     } catch (Exception e) {
    //         System.err.println("ApiClient: Failed to check IPv6 support: " + e.getMessage());
    //     }
    // }

    public static String createThread() {
        try {
            Response response = RestAssured.given()
                    .baseUri(BASE_URL)
                    .contentType(ContentType.JSON)
                    .body("{}")
                    .post("/api/assistants/threads");

            System.out.println("Create Thread Response Status: " + response.getStatusCode());
            String body = response.asString();
            System.out.println("Create Thread Response Body: " + body);

            if (response.getStatusCode() == 200 || response.getStatusCode() == 201) {
                return response.jsonPath().getString("threadId");
            } else if (response.getStatusCode() == 500) {
                System.err.println("=== API ERROR DETECTED ===");
                System.err.println("The server at bythanh.com returned 500 (Internal Server Error) with body: " + body);
                System.err.println("This is usually caused by server-side OpenAI API key issues or rate-limiting on your IP address.");
                System.err.println("If you are running on IPv4, please try switching to a network with IPv6 support or use a VPN.");
                System.err.println("==========================");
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
