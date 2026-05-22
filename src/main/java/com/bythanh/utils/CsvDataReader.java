package com.bythanh.utils;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


public class CsvDataReader {

    public static List<String[]> readTestData(String filePath) {
        List<String[]> records = new ArrayList<>();
        
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            
            String line;
            boolean isHeader = true;
            StringBuilder sb = new StringBuilder();
            
            while ((line = br.readLine()) != null) {
                // Handle UTF-8 BOM if present on the first line
                if (isHeader && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                
                sb.append(line);
                
                if (countQuotes(sb.toString()) % 2 != 0) {
                    sb.append("\n");
                    continue;
                }
                
                String recordLine = sb.toString();
                sb.setLength(0); // clear string builder
                
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                
                if (recordLine.trim().isEmpty()) {
                    continue;
                }
                
                String[] fields = parseCsvLine(recordLine);
                if (fields.length > 0 && !fields[0].isEmpty()) {
                    records.add(fields);
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return records;
    }

    private static int countQuotes(String str) {
        int count = 0;
        for (int i = 0; i < str.length(); i++) {
            if (str.charAt(i) == '"') {
                count++;
            }
        }
        return count;
    }

    private static String[] parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder curVal = new StringBuilder();
        boolean inQuotes = false;
        
        char[] chars = line.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            char ch = chars[i];
            
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < chars.length && chars[i + 1] == '"') {
                        curVal.append('"');
                        i++; // skip next quote
                    } else {
                        inQuotes = false;
                    }
                } else {
                    curVal.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    result.add(curVal.toString().trim());
                    curVal.setLength(0);
                } else {
                    curVal.append(ch);
                }
            }
        }
        
        result.add(curVal.toString().trim());
        return result.toArray(new String[0]);
    }
}
