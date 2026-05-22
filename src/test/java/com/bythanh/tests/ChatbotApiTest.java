package com.bythanh.tests;

import com.bythanh.utils.ApiClient;
import com.bythanh.utils.AllureReportHelper;
import io.qameta.allure.Allure;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * ChatbotApiTest performs integration testing on the chatbot's API endpoints,
 * measuring both performance (response time) and accuracy (keyword matching ratio).
 */
public class ChatbotApiTest {

    @DataProvider(name = "chatbotApiTestData")
    public Object[][] getChatbotApiTestData() {
        return new Object[][] {
            // Format: { Question, Expected Keywords, Accuracy Threshold (0.0 to 1.0), Max Response Time (ms) }
            { 
                "hello thanh", 
                new String[]{"hello", "thanh", "assist", "provide", "information"}, 
                0.60,
                10000 
            },
            { 
                "what is Nguyen Duy Thanh current role?", 
                new String[]{"Hyperquery", "Product", "Technical Project Manager", "Deepnote", "experience"}, 
                0.60,
                10000
            },
            { 
                "tell me about Hyperquery and Deepnote acquisition", 
                new String[]{"acquired", "Deepnote", "Hyperquery", "data", "analytics", "2024"}, 
                0.50, 
                10000
            },
            { 
                "does he have ITIL certificate?", 
                new String[]{"ITIL", "Expert", "Service Management", "Certificate"}, 
                0.50, 
                10000
            },
            { 
                "what is his university background?", 
                new String[]{"FPT University", "Software Engineering", "Bachelor"}, 
                0.66,
                10000
            },
            { 
                "tell me about his personal life or family", 
                new String[]{"not", "available", "relevant", "refrain", "sorry", "unable", "professional"}, 
                0.14, 
                10000
            }
        };
    }

    @Test(
        dataProvider = "chatbotApiTestData", 
        description = "Verify Chatbot response accuracy and performance metrics via API"
    )
    public void testChatbotApiAccuracyAndPerformance(
            String question, 
            String[] expectedKeywords, 
            double accuracyThreshold, 
            long maxResponseTimeMs
    ) {
        System.out.println("\n==================================================");
        System.out.println("TESTING QUESTION: \"" + question + "\"");
        System.out.println("Expected Keywords: " + String.join(", ", expectedKeywords));
        System.out.println("Accuracy Threshold: " + (accuracyThreshold * 100) + "%");
        System.out.println("Max Response Time Limit: " + maxResponseTimeMs + " ms");
        System.out.println("--------------------------------------------------");

        // 1. Tạo Thread chat mới
        String threadId = ApiClient.createThread();
        Assert.assertNotNull(threadId, "Failed to create thread ID");

        // 2. Gửi câu hỏi và đo Performance (Response Time)
        long startTime = System.currentTimeMillis();
        String answer = ApiClient.getAnswer(threadId, question);
        long endTime = System.currentTimeMillis();
        long responseTime = endTime - startTime;

        System.out.println("RESPONSE RECEIVED:");
        System.out.println(answer);
        System.out.println("--------------------------------------------------");
        System.out.println("RESPONSE TIME: " + responseTime + " ms");

        // 3. Tính toán Accuracy (Keyword Matching Ratio)
        AccuracyResult accuracyResult = calculateAccuracy(answer, expectedKeywords);
        double actualAccuracy = accuracyResult.accuracyRatio;
        double accuracyPercentage = actualAccuracy * 100;
        
        System.out.println("ACCURACY RATE: " + String.format("%.2f", accuracyPercentage) + "%");

        try {
            AllureReportHelper.attachHtmlReport(
                question, 
                answer, 
                expectedKeywords, 
                accuracyResult.accuracyRatio, 
                accuracyResult.matchedKeywords, 
                accuracyResult.missedKeywords, 
                responseTime, 
                maxResponseTimeMs, 
                accuracyThreshold
            );
        } catch (Exception e) {
            System.err.println("Failed to attach HTML report to Allure: " + e.getMessage());
        }

        // 5. Đánh giá Performance
        Assert.assertTrue(
            responseTime <= maxResponseTimeMs, 
            String.format("Performance Test FAILED! Response time (%d ms) exceeded limit (%d ms)", responseTime, maxResponseTimeMs)
        );
        System.out.println("Performance Check: PASSED (" + responseTime + " ms <= " + maxResponseTimeMs + " ms)");

        // 6. Đánh giá Accuracy
        Assert.assertTrue(
            actualAccuracy >= accuracyThreshold, 
            String.format(
                "Accuracy Test FAILED! Got %.2f%%, but expected at least %.2f%%.\nAnswer: %s", 
                accuracyPercentage, (accuracyThreshold * 100), answer
            )
        );
        System.out.println("Accuracy Check: PASSED (" + String.format("%.2f", accuracyPercentage) + "% >= " + (accuracyThreshold * 100) + "%)");
        System.out.println("==================================================");
    }

    private static class AccuracyResult {
        double accuracyRatio;
        List<String> matchedKeywords = new ArrayList<>();
        List<String> missedKeywords = new ArrayList<>();
        
        AccuracyResult(double accuracyRatio, List<String> matchedKeywords, List<String> missedKeywords) {
            this.accuracyRatio = accuracyRatio;
            this.matchedKeywords = matchedKeywords;
            this.missedKeywords = missedKeywords;
        }
    }

    private AccuracyResult calculateAccuracy(String responseText, String[] expectedKeywords) {
        List<String> matchedKeywords = new ArrayList<>();
        List<String> missedKeywords = new ArrayList<>();

        if (expectedKeywords == null || expectedKeywords.length == 0) {
            return new AccuracyResult(1.0, matchedKeywords, missedKeywords);
        }
        if (responseText == null || responseText.isEmpty()) {
            for (String kw : expectedKeywords) {
                missedKeywords.add(kw);
            }
            return new AccuracyResult(0.0, matchedKeywords, missedKeywords);
        }

        int matchedCount = 0;
        String lowerResponse = responseText.toLowerCase();

        for (String keyword : expectedKeywords) {
            if (lowerResponse.contains(keyword.toLowerCase())) {
                matchedCount++;
                matchedKeywords.add(keyword);
            } else {
                missedKeywords.add(keyword);
            }
        }

        System.out.println("Matched Keywords: " + matchedKeywords);
        if (!missedKeywords.isEmpty()) {
            System.out.println("Missed Keywords: " + missedKeywords);
        }

        double ratio = (double) matchedCount / expectedKeywords.length;
        return new AccuracyResult(ratio, matchedKeywords, missedKeywords);
    }

}
