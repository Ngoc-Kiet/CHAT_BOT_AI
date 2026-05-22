package com.bythanh.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.ArrayList;
import java.util.List;
import com.bythanh.utils.Profile;

public class HomePage extends BasePage {

    private final String pageUrl = Profile.BASE_URL;
    private final By chatContainer = By.id("chatContainer");
    private final By chatInput = By.cssSelector("#chatContainer input[placeholder='Enter your question']");
    private final By sendButton = By.cssSelector("#chatContainer button[type='submit']");
    private final By waitingMessage = By.id("waitingMessage");
    private final By messagesContainer = By.cssSelector("div[class*='chat_messages']");
    private final By userMessagesList = By.cssSelector("div[class*='chat_userMessage']");
    private final By assistantMessagesList = By.cssSelector("div[class*='chat_assistantMessage']");
     private final By robotContainer = By.id("robotContainer");
    private final By experienceText = By.id("experienceText");
    private final By footerText = By.id("footer");
    private final By experienceLinks = By.cssSelector("#experienceText a");
    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(pageUrl);
        return this;
    }

    public HomePage waitForChatInputReady() {
        waitForElementVisible(chatContainer);
        waitForElementVisible(chatInput);
        return this;
    }
    public HomePage enterQuestion(String question) {
        sendKeys(chatInput, question);
        return this;
    }

    public HomePage clickSendButton() {
        click(sendButton);
        return this;
    }

    public HomePage pressEnterInInput() {
        WebElement inputElement = waitForElementVisible(chatInput);
        inputElement.sendKeys(Keys.ENTER);
        return this;
    }
    
    public HomePage sendMessage(String question) {
        waitForChatInputReady();
        enterQuestion(question);
        clickSendButton();
        return this;
    }

    public HomePage sendMessageByEnter(String question) {
        waitForChatInputReady();
        enterQuestion(question);
        pressEnterInInput();
        return this;
    }

    public HomePage waitForBotResponse() {
        try {
            new WebDriverWait(driver, java.time.Duration.ofSeconds(2))
                    .until(ExpectedConditions.visibilityOfElementLocated(waitingMessage));
        } catch (Exception e) {
        }
        waitForElementInvisible(waitingMessage);
        new WebDriverWait(driver, java.time.Duration.ofSeconds(15))
                .until(d -> {
                    try {
                        String lastResponse = getLastBotResponse().trim();
                        return !lastResponse.isEmpty() && !lastResponse.matches("^[\\.\\s]+$");
                    } catch (Exception e) {
                        return false;
                    }
                });
                
        return this;
    }

    public String getLastBotResponse() {
        List<WebElement> botMsgs = findElements(assistantMessagesList);
        if (botMsgs.isEmpty()) {
            return "";
        }
        for (int i = botMsgs.size() - 1; i >= 0; i--) {
            WebElement msg = botMsgs.get(i);
            String idAttr = msg.getAttribute("id");
            if (idAttr == null || !idAttr.equals("waitingMessage")) {
                return msg.getText();
            }
        }
        return "";
    }

    public List<String> getAllBotResponses() {
        List<WebElement> elements = findElements(assistantMessagesList);
        List<String> responses = new ArrayList<>();
        for (WebElement element : elements) {
            String idAttr = element.getAttribute("id");
            if (idAttr == null || !idAttr.equals("waitingMessage")) {
                responses.add(element.getText());
            }
        }
        return responses;
    }

    public List<String> getAllUserMessages() {
        List<WebElement> elements = findElements(userMessagesList);
        List<String> messages = new ArrayList<>();
        for (WebElement element : elements) {
            messages.add(element.getText());
        }
        return messages;
    }

    public boolean isWaitingMessageDisplayed() {
        return isElementDisplayed(waitingMessage);
    }

    public boolean isSendButtonEnabled() {
        try {
            return driver.findElement(sendButton).isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isChatInputFocused() {
        WebElement activeElement = driver.switchTo().activeElement();
        WebElement inputElement = driver.findElement(chatInput);
        return activeElement.equals(inputElement);
    }

    public String getChatInputValue() {
        return getElementAttribute(chatInput, "value");
    }

    public boolean isRobotContainerDisplayed() {
        return isElementDisplayed(robotContainer);
    }

    public HomePage scrollToExperienceSection() {
        scrollToElement(experienceText);
        return this;
    }

    public String getExperienceTextContent() {
        return getText(experienceText);
    }

    public List<String> getExperienceLinks() {
        List<WebElement> elements = findElements(experienceLinks);
        List<String> links = new ArrayList<>();
        for (WebElement element : elements) {
            links.add(element.getAttribute("href"));
        }
        return links;
    }
    public String getFooterTextContent() {
        scrollToBottom();
        return getText(footerText);
    }
}
