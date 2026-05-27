package com.bythanh.tests;

import com.bythanh.utils.Profile;
import com.bythanh.utils.ScreenRecorderUtil;
import com.bythanh.utils.CsvDataReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import io.qameta.allure.Allure;
import io.qameta.allure.Attachment;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static com.bythanh.utils.Profile.Data_Driven;


public class BaseTest {
    protected static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp(java.lang.reflect.Method method) {
        WebDriverManager.chromedriver().setup();
        
        ChromeOptions options = new ChromeOptions();
        
        // Allow overriding headless mode via system property
        String headlessProp = System.getProperty("headless", "false");
        if (Boolean.parseBoolean(headlessProp)) {
            options.addArguments("--headless=new");
        }
        
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--user-agent=Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");

        WebDriver driverInstance = new ChromeDriver(options);
        driverThreadLocal.set(driverInstance);

        getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        getDriver().manage().window().maximize();

        // Start screen recording for UI tests
        try {
            ScreenRecorderUtil.startRecord(method.getName());
        } catch (Exception e) {
            System.err.println("Could not start recording for: " + method.getName() + " - " + e.getMessage());
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        WebDriver driverInstance = getDriver();
        String testName = result.getName();
        String status = (result.getStatus() == ITestResult.SUCCESS) ? "PASS" : 
                        (result.getStatus() == ITestResult.FAILURE) ? "FAIL" : "SKIP";

        // 1. Capture screenshot if WebDriver is active and test is not skipped
        if (driverInstance != null && result.getStatus() != ITestResult.SKIP) {
            try {
                System.out.println("BaseTest: Capturing screenshot for " + testName + " (" + status + ")");
                byte[] screenshot = ((TakesScreenshot) driverInstance).getScreenshotAs(OutputType.BYTES);
                io.qameta.allure.Allure.addAttachment("Screenshot - " + testName + " - " + status, "image/png", 
                        new ByteArrayInputStream(screenshot), "png");
            } catch (Exception e) {
                System.err.println("BaseTest: Failed to capture screenshot - " + e.getMessage());
            }
        }

        // 2. Stop recording and attach the video
        try {
            ScreenRecorderUtil.stopRecord();
            File videoFile = new File("./recordings/" + result.getMethod().getMethodName() + ".avi");
            if (videoFile.exists()) {
                if (result.getStatus() != ITestResult.SKIP) {
                    System.out.println("BaseTest: Attaching video for " + testName + " (" + status + ")");
                    File mp4File = ScreenRecorderUtil.convertAviToMp4(videoFile);
                    if (mp4File != null && mp4File.exists()) {
                        byte[] videoBytes = Files.readAllBytes(mp4File.toPath());
                        io.qameta.allure.Allure.addAttachment("Video - " + testName + " - " + status, "video/mp4", 
                                new ByteArrayInputStream(videoBytes), "mp4");
                        mp4File.delete();
                    } else {
                        System.out.println("BaseTest: Fallback to attach AVI video for " + testName);
                        byte[] videoBytes = Files.readAllBytes(videoFile.toPath());
                        io.qameta.allure.Allure.addAttachment("Video - " + testName + " - " + status, "video/avi", 
                                new java.io.ByteArrayInputStream(videoBytes), "avi");
                    }
                }
                // Clean up local recording file
                videoFile.delete();
            }
        } catch (Exception e) {
            System.err.println("BaseTest: Failed to process video recording - " + e.getMessage());
        }

        // 3. Quit driver
        if (driverInstance != null) {
            try {
                driverInstance.quit();
            } catch (Exception e) {
                System.err.println("Error while quitting driver: " + e.getMessage());
            } finally {
                driverThreadLocal.remove();
            }
        }
    }

    protected String getQuestionFromCsv(String tcId) {
        String csvPath = Profile.Data_Driven;
        List<String[]> allCases = CsvDataReader.readTestData(csvPath);
        for (String[] tc : allCases) {
            if (tc[0].equals(tcId)) {
                String questionData = tc[6];
                String question = questionData;
                if (question.startsWith("Câu hỏi: ")) {
                    question = question.substring("Câu hỏi: ".length());
                } else if (question.startsWith("Câu hỏi trước khi reload: ")) {
                    question = question.substring("Câu hỏi trước khi reload: ".length());
                }
                
                if (question.startsWith("\"") && question.endsWith("\"")) {
                    question = question.substring(1, question.length() - 1);
                }
                return question.trim();
            }
        }
        throw new RuntimeException("Test case ID " + tcId + " not found in CSV!");
    }

    @DataProvider(name = "criticalTestCasesFromCsv")
    public Object[][] getCriticalCasesFromCsv() {
        String csvPath = Profile.Data_Driven;
        List<String[]> allCases = CsvDataReader.readTestData(csvPath);
        List<String[]> selectedCases = new ArrayList<>();
        
        boolean runAll = Boolean.parseBoolean(System.getProperty("runAllCsvTests", "false"));
        
        List<String> defaultTcs = java.util.Arrays.asList(
            "BYTHANH_CHATBOT_TC_010",
            "BYTHANH_CHATBOT_TC_011",
            "BYTHANH_CHATBOT_TC_019",
            "BYTHANH_CHATBOT_TC_020",
            "BYTHANH_CHATBOT_TC_021",
            "BYTHANH_CHATBOT_TC_025",
            "BYTHANH_CHATBOT_TC_030",
            "BYTHANH_CHATBOT_TC_040",
            "BYTHANH_CHATBOT_TC_041",
            "BYTHANH_CHATBOT_TC_042",
            "BYTHANH_CHATBOT_TC_043",
            "BYTHANH_CHATBOT_TC_044",
            "BYTHANH_CHATBOT_TC_050",
            "BYTHANH_CHATBOT_TC_065",
            "BYTHANH_CHATBOT_TC_067",
            "BYTHANH_CHATBOT_TC_069"
        );

        for (String[] tc : allCases) {
            String id = tc[0];
            String testData = tc[6];
            
            if (id == null || id.trim().isEmpty() || id.equals("TC ID")) {
                continue;
            }

            if (runAll) {
                if (testData != null && !testData.trim().isEmpty() && !testData.equalsIgnoreCase("N/A")) {
                    if (!id.equals("BYTHANH_CHATBOT_TC_013") &&
                        !id.equals("BYTHANH_CHATBOT_TC_014") &&
                        !id.equals("BYTHANH_CHATBOT_TC_015") &&
                        !id.equals("BYTHANH_CHATBOT_TC_017") &&
                        !id.equals("BYTHANH_CHATBOT_TC_051") &&
                        !id.equals("BYTHANH_CHATBOT_TC_052") &&
                        !id.equals("BYTHANH_CHATBOT_TC_057") &&
                        !id.equals("BYTHANH_CHATBOT_TC_058") &&
                        !id.equals("BYTHANH_CHATBOT_TC_059") &&
                        !id.equals("BYTHANH_CHATBOT_TC_061") &&
                        !id.equals("BYTHANH_CHATBOT_TC_062") &&
                        !id.equals("BYTHANH_CHATBOT_TC_070")
                    ) {
                        selectedCases.add(tc);
                    }
                }
            } else {
                if (defaultTcs.contains(id)) {
                    selectedCases.add(tc);
                }
            }
        }

        Object[][] data = new Object[selectedCases.size()][1];
        for (int i = 0; i < selectedCases.size(); i++) {
            data[i][0] = selectedCases.get(i);
        }
        return data;
    }
}
