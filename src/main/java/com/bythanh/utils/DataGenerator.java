package com.bythanh.utils;

import com.github.javafaker.Faker;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

public class DataGenerator {

    private static final Faker faker = new Faker();
    private static final Random random = new Random();


    private static String getTimestamp() {
        return new SimpleDateFormat("yyyyMMdd").format(new Date());
    }

   
    private static String getRandomHex() {
        return Integer.toHexString(random.nextInt(0xF000) + 0x1000).toUpperCase();
    }


    public static String generateEmail(String testName) {
        String cleanTestName = testName.replaceAll("\\s+", "");
        return "auto_" + cleanTestName + "_" + getTimestamp() + "_" + getRandomHex() + "@test.com";
    }


    public static String generateUsername(String testName) {
        String cleanTestName = testName.replaceAll("\\s+", "");
        return "auto_" + cleanTestName + "_" + getTimestamp() + "_" + getRandomHex();
    }


    public static String generateCode(String prefix) {
        return prefix.toUpperCase() + "-" + getTimestamp() + "-" + getRandomHex();
    }


    public static String generatePhone() {
        StringBuilder phone = new StringBuilder("09");
        for (int i = 0; i < 8; i++) {
            phone.append(random.nextInt(10));
        }
        return phone.toString();
    }


    public static String generateLongString(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append("A");
        }
        return sb.toString();
    }

    public static String generateXssPayload() {
        return "<script>alert('xss')</script>";
    }

    public static String generateSqlInjectionPayload() {
        return "' OR 1=1 --";
    }


    public static String generateFullName() {
        return faker.name().fullName();
    }
}
