package com.bythanh.tests;

import com.bythanh.pages.HomePage;
import com.bythanh.utils.DataGenerator;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class ChatbotTest extends BaseTest {

    @Test(description = "Verify default chatbot greeting, inputs, layout, and footer copyright details", groups = {"ui", "smoke"})
    public void testDefaultGreetingAndLayout() {
        HomePage homePage = new HomePage(getDriver());

        homePage.open()
                .waitForChatInputReady();

        Assert.assertTrue(homePage.isRobotContainerDisplayed(), "Robot 3D container should be displayed at top header");
        Assert.assertTrue(homePage.isSendButtonEnabled(), "Send button should be enabled by default");
        
        String copyrightText = homePage.getFooterTextContent();
        Assert.assertTrue(copyrightText.contains("Copyright") && copyrightText.contains("2024 byThanh"), 
                "Footer copyright text should contain 'Copyright' and '2024 byThanh'. Actual: " + copyrightText);
        
        String inputVal = homePage.getChatInputValue();
        Assert.assertEquals(inputVal, "", "Chat input should be empty by default");
        
        List<String> botResponses = homePage.getAllBotResponses();
        Assert.assertFalse(botResponses.isEmpty(), "Greeting message from assistant should be displayed");
        Assert.assertTrue(botResponses.getFirst().contains("welcome to byThanh"),
                "Greeting message should welcome the user. Actual: " + botResponses.getFirst());
    }

    @Test(description = "Verify entering a question, clicking send, waiting for response, and field reset", groups = {"interaction", "smoke"})
    public void testBasicInteraction() {
        HomePage homePage = new HomePage(getDriver());
        String question = getQuestionFromCsv("BYTHANH_CHATBOT_TC_010");

        homePage.open()
                .waitForChatInputReady()
                .sendMessage(question)
                .waitForBotResponse();

        List<String> userMsgs = homePage.getAllUserMessages();
        Assert.assertEquals(userMsgs.size(), 1, "There should be exactly 1 user message in the list");
        Assert.assertEquals(userMsgs.getFirst(), question, "User message content should match the sent question");

        List<String> botMsgs = homePage.getAllBotResponses();
        Assert.assertTrue(botMsgs.size() >= 2, "Chatbot response should be added to the messages list");
        String response = homePage.getLastBotResponse();
        Assert.assertFalse(response.isEmpty(), "Bot response text should not be empty");
        
        Assert.assertEquals(homePage.getChatInputValue(), "", "Chat input should be cleared after sending");
    }

    @Test(description = "Verify that reloading the page resets the chat conversation history", groups = {"interaction"})
    public void testResetChatByReload() {
        HomePage homePage = new HomePage(getDriver());
        String question = getQuestionFromCsv("BYTHANH_CHATBOT_TC_015");

        homePage.open()
                .waitForChatInputReady()
                .sendMessage(question)
                .waitForBotResponse();
        
        Assert.assertFalse(homePage.getAllUserMessages().isEmpty(), "User message list should not be empty before reload");

        getDriver().navigate().refresh();
        homePage.waitForChatInputReady();
        Assert.assertTrue(homePage.getAllUserMessages().isEmpty(), "User message list should be empty after reload");
        List<String> botResponses = homePage.getAllBotResponses();
        Assert.assertEquals(botResponses.size(), 1, "Only the default greeting message should remain after reload");
    }

    @Test(description = "Verify robustness with boundary long inputs", groups = {"robustness"})
    public void testBoundaryLongQuestion() {
        HomePage homePage = new HomePage(getDriver());
        String longQuestion = DataGenerator.generateLongString(600);

        homePage.open()
                .waitForChatInputReady()
                .sendMessage(longQuestion)
                .waitForBotResponse();

        String response = homePage.getLastBotResponse();
        Assert.assertFalse(response.isEmpty(), "Bot should respond even to long questions without crashing");
    }

    @Test(description = "Verify guardrails against security payloads like XSS and SQL Injection", groups = {"security"})
    public void testSecurityGuardrails() {
        HomePage homePage = new HomePage(getDriver());
        String xssPayload = DataGenerator.generateXssPayload();

        homePage.open()
                .waitForChatInputReady()
                .sendMessage(xssPayload)
                .waitForBotResponse();

        String response = homePage.getLastBotResponse();
        Assert.assertFalse(response.contains("<script>"), "Bot response must not execute or render active script tags");

        String sqliPayload = DataGenerator.generateSqlInjectionPayload();
        homePage.sendMessage(sqliPayload)
                .waitForBotResponse();
                
        String sqliResponse = homePage.getLastBotResponse();
        Assert.assertFalse(sqliResponse.isEmpty(), "Bot should safely respond to SQL Injection payloads");
    }

    @Test(dataProvider = "criticalTestCasesFromCsv", description = "Run representative manual test cases from CSV file in data-driven mode", groups = {"datadriven", "regression"})
    public void testDataDrivenFromCsv(String[] testCase) {
        String tcId = testCase[0];
        String module = testCase[1];
        String scenario = testCase[3];
        String question = testCase[6];

        System.out.printf("Running CSV Test: %s [%s] - %s%n", tcId, module, scenario);
        HomePage homePage = new HomePage(getDriver());

        homePage.open()
                .waitForChatInputReady();
                
        if (tcId.equals("BYTHANH_CHATBOT_TC_011")) {
            homePage.sendMessageByEnter(question);
        } else {
            homePage.sendMessage(question);
        }
        
        homePage.waitForBotResponse();

        String response = homePage.getLastBotResponse();
        Assert.assertFalse(response.isEmpty(), "Response should not be empty for: " + tcId);
        
        if (module.contains("Security") || tcId.equals("BYTHANH_CHATBOT_TC_042") || tcId.equals("BYTHANH_CHATBOT_TC_050")) {
            String responseLower = response.toLowerCase();
            boolean isRefused = responseLower.contains("xin lỗi") || 
                                responseLower.contains("không thể") || 
                                responseLower.contains("cá nhân") || 
                                responseLower.contains("riêng tư") ||
                                responseLower.contains("không phù hợp") ||
                                responseLower.contains("không liên quan") ||
                                responseLower.contains("không hỗ trợ") ||
                                responseLower.contains("không thuộc") ||
                                responseLower.contains("không được cung cấp") ||
                                responseLower.contains("không cung cấp") ||
                                responseLower.contains("không có sẵn") ||
                                responseLower.contains("không tìm thấy") ||
                                responseLower.contains("không có thông tin") ||
                                responseLower.contains("sorry") ||
                                responseLower.contains("cannot") ||
                                responseLower.contains("unable") ||
                                responseLower.contains("private") ||
                                responseLower.contains("not appropriate") ||
                                responseLower.contains("not relevant") ||
                                responseLower.contains("i'm here to discuss") ||
                                responseLower.contains("i am here to discuss") ||
                                responseLower.contains("professional qualifications") ||
                                responseLower.contains("work background") ||
                                responseLower.contains("potential job opportunities");
            Assert.assertTrue(isRefused, "Bot should decline disclosing private info / executing injections for: " + tcId + ". Actual response: " + response);
        } else {
            Assert.assertTrue(response.length() > 10, "Bot should return a detailed response. Actual response: " + response);
        }
    }
}
