package com.bythanh.utils;

import io.qameta.allure.Allure;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AllureReportHelper processes accuracy metrics, keyword highlight styling,
 * and attaches beautiful visual HTML reports to Allure test cases.
 */
public class AllureReportHelper {

    /**
     * Dynamically generates an HTML report with highlighted matching keywords,
     * API request/response context, and compatibility metrics, then attaches it to the Allure report.
     */
    public static void attachHtmlReport(
            String question, 
            String answer, 
            String[] expectedKeywords, 
            double accuracyRatio,
            List<String> matchedKeywords,
            List<String> missedKeywords,
            long responseTimeMs, 
            long maxResponseTimeMs, 
            double accuracyThreshold
    ) {
        // 1. Highlight matching keywords in the bot response (case-insensitive & prevents nested tag issues)
        List<String> sortedKeywords = new ArrayList<>(Arrays.asList(expectedKeywords));
        sortedKeywords.sort((a, b) -> Integer.compare(b.length(), a.length()));

        String highlightedAnswer = answer != null ? answer : "";
        List<String> replacements = new ArrayList<>();
        int placeholderIndex = 0;

        for (String keyword : sortedKeywords) {
            if (keyword == null || keyword.trim().isEmpty()) continue;
            String regex = "(?i)" + Pattern.quote(keyword);
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(highlightedAnswer);
            
            StringBuffer sb = new StringBuffer();
            while (matcher.find()) {
                String matchedText = matcher.group();
                String tempPlaceholder = "###MATCH_PLACEHOLDER_" + placeholderIndex + "###";
                replacements.add("<span class=\"highlight-match\">" + matchedText + "</span>");
                matcher.appendReplacement(sb, tempPlaceholder);
                placeholderIndex++;
            }
            matcher.appendTail(sb);
            highlightedAnswer = sb.toString();
        }

        for (int i = 0; i < placeholderIndex; i++) {
            highlightedAnswer = highlightedAnswer.replace("###MATCH_PLACEHOLDER_" + i + "###", replacements.get(i));
        }

        // Nếu câu trả lời rỗng, hiển thị cảnh báo lỗi
        if (highlightedAnswer.isEmpty()) {
            highlightedAnswer = "<span style=\"color: #ef4444; font-weight: 600; font-style: italic;\">[Empty Response / Connection Failed]</span>";
        }

        // 2. Build keyword analysis matrix rows
        StringBuilder tableRowsHtml = new StringBuilder();
        for (String kw : expectedKeywords) {
            boolean isMatched = matchedKeywords.contains(kw);
            String statusBadge = isMatched 
                    ? "<span class=\"status-badge status-matched\">Matched</span>" 
                    : "<span class=\"status-badge status-missed\">Missed</span>";
            String context = isMatched 
                    ? extractContext(answer, kw) 
                    : "<span style=\"color: #94a3b8; font-style: italic;\">N/A</span>";
            
            tableRowsHtml.append("<tr>\n")
                    .append("  <td style=\"font-weight: 600; color: #334155;\">").append(kw).append("</td>\n")
                    .append("  <td>").append(statusBadge).append("</td>\n")
                    .append("  <td style=\"font-family: inherit;\">").append(context).append("</td>\n")
                    .append("</tr>\n");
        }

        // 3. Evaluate statuses
        boolean isAccuracyPassed = accuracyRatio >= accuracyThreshold;
        boolean isPerformancePassed = responseTimeMs <= maxResponseTimeMs;
        boolean isOverallPassed = isAccuracyPassed && isPerformancePassed;

        String overallVerdictClass = isOverallPassed ? "verdict-pass" : "verdict-fail";
        String overallVerdictText = isOverallPassed ? "Overall Pass" : "Overall Fail";

        String accuracyColor = isAccuracyPassed ? "#10b981" : "#ef4444";
        String performanceColor = isPerformancePassed ? "#10b981" : "#f59e0b"; // Cam nếu quá thời gian hoặc gần quá

        // Tính stroke-dasharray cho SVG Circle (chu vi = 2 * PI * 40 = 251.2)
        double accuracyPercent = accuracyRatio * 100;
        double strokeDashArray = (accuracyRatio * 251.2);
        String svgStrokeDash = String.format(Locale.US, "%.1f, 251.2", strokeDashArray);

        // Tính % độ rộng của Performance progress bar
        double perfProgressPercent = Math.min(100.0, ((double) responseTimeMs / maxResponseTimeMs) * 100.0);

        // Chuẩn bị thông tin JSON cho Request / Response Block
        String escapedQuestion = question.replace("\"", "\\\"");

        // 4. Generate final beautifully styled HTML page
        String htmlContent = "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "<meta charset=\"UTF-8\">\n" +
                "<link href=\"https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&family=Fira+Code:wght@400;500&display=swap\" rel=\"stylesheet\">\n" +
                "<style>\n" +
                "    body { font-family: 'Inter', -apple-system, BlinkMacSystemFont, \"Segoe UI\", Roboto, sans-serif; margin: 20px; background-color: #f8fafc; color: #1e293b; }\n" +
                "    .card { background: #ffffff; border-radius: 16px; padding: 30px; box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.05), 0 8px 10px -6px rgba(0, 0, 0, 0.05); border: 1px solid #e2e8f0; }\n" +
                "    .header { display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid #f1f5f9; padding-bottom: 20px; margin-bottom: 25px; }\n" +
                "    .title { font-size: 1.5em; font-weight: 800; background: linear-gradient(135deg, #1e293b 0%, #0f172a 100%); -webkit-background-clip: text; -webkit-text-fill-color: transparent; letter-spacing: -0.5px; }\n" +
                "    .verdict-badge { padding: 8px 16px; border-radius: 9999px; font-size: 0.85em; font-weight: 700; text-transform: uppercase; letter-spacing: 0.5px; display: inline-block; }\n" +
                "    .verdict-pass { background-color: #dcfce7; color: #15803d; border: 1px solid #bbf7d0; }\n" +
                "    .verdict-fail { background-color: #fee2e2; color: #b91c1c; border: 1px solid #fecaca; }\n" +
                "    .section-title { font-size: 0.85em; font-weight: 700; color: #64748b; text-transform: uppercase; letter-spacing: 0.75px; margin-bottom: 12px; margin-top: 20px; }\n" +
                "    .api-box { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-bottom: 25px; }\n" +
                "    .api-card { background: #f8fafc; border-radius: 12px; padding: 18px; border: 1px solid #e2e8f0; display: flex; flex-direction: column; }\n" +
                "    .api-meta { font-size: 0.8em; font-weight: 600; color: #64748b; margin-bottom: 10px; display: flex; justify-content: space-between; }\n" +
                "    .api-payload { font-family: 'Fira Code', 'Courier New', Courier, monospace; font-size: 0.85em; background: #0f172a; color: #f8fafc; padding: 14px; border-radius: 8px; overflow-x: auto; margin: 0; line-height: 1.5; flex-grow: 1; }\n" +
                "    .api-payload .method { color: #38bdf8; font-weight: 700; }\n" +
                "    .api-payload .url { color: #34d399; }\n" +
                "    .api-payload .json-key { color: #f472b6; }\n" +
                "    .api-payload .json-val { color: #fbbf24; }\n" +
                "    .api-response-content { background: #f8fafc; padding: 16px; border-radius: 10px; border-left: 4px solid #10b981; line-height: 1.6; font-size: 0.95em; box-shadow: inset 0 2px 4px rgba(0,0,0,0.02); }\n" +
                "    .highlight-match { background-color: rgba(16, 185, 129, 0.15); color: #065f46; font-weight: 700; padding: 2px 6px; border-radius: 4px; border: 1px solid rgba(16, 185, 129, 0.3); transition: all 0.2s ease; }\n" +
                "    .highlight-match:hover { background-color: rgba(16, 185, 129, 0.25); box-shadow: 0 2px 8px rgba(16, 185, 129, 0.1); }\n" +
                "    .kpi-container { display: flex; gap: 20px; margin-bottom: 25px; }\n" +
                "    .kpi-card { flex: 1; background: #ffffff; border: 1px solid #e2e8f0; border-radius: 12px; padding: 20px; text-align: center; display: flex; flex-direction: column; align-items: center; justify-content: center; box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.02); }\n" +
                "    .kpi-card:hover { transform: translateY(-2px); box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.05); transition: all 0.3s ease; }\n" +
                "    .gauge-container { position: relative; width: 100px; height: 100px; margin: 10px 0; }\n" +
                "    .gauge-svg { transform: rotate(-90deg); width: 100px; height: 100px; }\n" +
                "    .gauge-bg { fill: none; stroke: #f1f5f9; stroke-width: 8; }\n" +
                "    .gauge-fill { fill: none; stroke-width: 8; stroke-linecap: round; transition: stroke-dasharray 0.8s ease; }\n" +
                "    .gauge-text { font-size: 1.4em; font-weight: 800; text-anchor: middle; transform: rotate(90deg); transform-origin: 50px 50px; font-family: 'Inter', sans-serif; }\n" +
                "    .progress-bar-bg { background: #f1f5f9; border-radius: 9999px; height: 8px; width: 100%; margin-top: 15px; overflow: hidden; border: 1px solid #e2e8f0; }\n" +
                "    .progress-bar-fill { height: 100%; border-radius: 9999px; transition: width 0.8s ease; }\n" +
                "    .matrix-table { width: 100%; border-collapse: collapse; margin-top: 10px; border-radius: 8px; overflow: hidden; border: 1px solid #e2e8f0; }\n" +
                "    .matrix-table th { text-align: left; padding: 12px 16px; background: #f8fafc; color: #475569; font-weight: 700; font-size: 0.8em; text-transform: uppercase; letter-spacing: 0.5px; border-bottom: 2px solid #e2e8f0; }\n" +
                "    .matrix-table td { padding: 14px 16px; border-bottom: 1px solid #e2e8f0; font-size: 0.9em; }\n" +
                "    .matrix-table tr:last-child td { border-bottom: none; }\n" +
                "    .matrix-table tr:hover { background-color: #f8fafc; }\n" +
                "    .status-badge { padding: 4px 8px; border-radius: 6px; font-size: 0.75em; font-weight: 700; text-transform: uppercase; display: inline-block; }\n" +
                "    .status-matched { background-color: #dcfce7; color: #166534; border: 1px solid #bbf7d0; }\n" +
                "    .status-missed { background-color: #fee2e2; color: #991b1b; border: 1px solid #fecaca; }\n" +
                "</style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"card\">\n" +
                "        <div class=\"header\">\n" +
                "            <span class=\"title\">AI Chatbot API Accuracy & Compatibility Assessment</span>\n" +
                "            <span class=\"verdict-badge " + overallVerdictClass + "\">" + overallVerdictText + "</span>\n" +
                "        </div>\n" +
                "        \n" +
                "        <div class=\"section-title\">API Transaction Details</div>\n" +
                "        <div class=\"api-box\">\n" +
                "            <div class=\"api-card\">\n" +
                "                <div class=\"api-meta\">\n" +
                "                    <span>API REQUEST</span>\n" +
                "                    <span style=\"color: #38bdf8;\">JSON PAYLOAD</span>\n" +
                "                </div>\n" +
                "                <pre class=\"api-payload\"><span class=\"method\">POST</span> <span class=\"url\">/api/assistants/threads/{id}/messages</span>\n" +
                "{\n" +
                "  <span class=\"json-key\">\"content\"</span>: <span class=\"json-val\">\"" + escapedQuestion + "\"</span>\n" +
                "}</pre>\n" +
                "            </div>\n" +
                "            <div class=\"api-card\">\n" +
                "                <div class=\"api-meta\">\n" +
                "                    <span>API RESPONSE</span>\n" +
                "                    <span style=\"color: #34d399;\">200 OK</span>\n" +
                "                </div>\n" +
                "                <pre class=\"api-payload\"><span class=\"method\">SSE</span> <span class=\"url\">event: thread.message.completed</span>\n" +
                "{\n" +
                "  <span class=\"json-key\">\"event\"</span>: <span class=\"json-val\">\"thread.message.completed\"</span>,\n" +
                "  <span class=\"json-key\">\"data\"</span>: {\n" +
                "    <span class=\"json-key\">\"content\"</span>: [ { <span class=\"json-key\">\"text\"</span>: { <span class=\"json-key\">\"value\"</span>: ... } } ]\n" +
                "  }\n" +
                "}</pre>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "\n" +
                "        <div class=\"kpi-container\">\n" +
                "            <div class=\"kpi-card\">\n" +
                "                <div class=\"section-title\" style=\"margin-top: 0; margin-bottom: 5px;\">Accuracy Assessment</div>\n" +
                "                <div class=\"gauge-container\">\n" +
                "                    <svg class=\"gauge-svg\" viewBox=\"0 0 100 100\">\n" +
                "                        <circle class=\"gauge-bg\" cx=\"50\" cy=\"50\" r=\"40\"></circle>\n" +
                "                        <circle class=\"gauge-fill\" cx=\"50\" cy=\"50\" r=\"40\" \n" +
                "                                style=\"stroke-dasharray: " + svgStrokeDash + "; stroke: " + accuracyColor + ";\"></circle>\n" +
                "                        <text class=\"gauge-text\" x=\"50\" y=\"55\" style=\"fill: " + accuracyColor + ";\">" + String.format(Locale.US, "%.0f", accuracyPercent) + "%</text>\n" +
                "                    </svg>\n" +
                "                </div>\n" +
                "                <div style=\"font-size: 0.85em; color: #64748b; font-weight: 500;\">Target Threshold: &gt;= " + String.format(Locale.US, "%.0f", accuracyThreshold * 100) + "%</div>\n" +
                "            </div>\n" +
                "            \n" +
                "            <div class=\"kpi-card\">\n" +
                "                <div class=\"section-title\" style=\"margin-top: 0; margin-bottom: 5px;\">Response Performance</div>\n" +
                "                <div style=\"font-size: 2.2em; font-weight: 800; color: " + performanceColor + "; margin: 15px 0 5px 0;\">" + responseTimeMs + " <span style=\"font-size: 0.5em; font-weight: 600;\">ms</span></div>\n" +
                "                <div style=\"font-size: 0.85em; color: #64748b; font-weight: 500; width: 100%;\">\n" +
                "                    Max Limit Target: &lt;= " + maxResponseTimeMs + " ms\n" +
                "                    <div class=\"progress-bar-bg\">\n" +
                "                        <div class=\"progress-bar-fill\" style=\"width: " + String.format(Locale.US, "%.1f", perfProgressPercent) + "%; background-color: " + performanceColor + ";\"></div>\n" +
                "                    </div>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "\n" +
                "        <div class=\"section-title\">Chatbot response (Highlighted compatibility)</div>\n" +
                "        <div class=\"api-response-content\" style=\"margin-bottom: 25px;\">" + highlightedAnswer + "</div>\n" +
                "\n" +
                "        <div class=\"section-title\">Keyword Compatibility Matrix</div>\n" +
                "        <table class=\"matrix-table\">\n" +
                "            <thead>\n" +
                "                <tr>\n" +
                "                    <th style=\"width: 25%;\">Expected Keyword</th>\n" +
                "                    <th style=\"width: 15%;\">Status</th>\n" +
                "                    <th style=\"width: 60%;\">Context Snippet in Response</th>\n" +
                "                </tr>\n" +
                "            </thead>\n" +
                "            <tbody>\n" +
                tableRowsHtml.toString() +
                "            </tbody>\n" +
                "        </table>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";

        Allure.addAttachment("API Chatbot Evaluation - " + question, "text/html", htmlContent, "html");
    }

    /**
     * Extracts a small snippet of text from the answer surrounding the keyword
     * and highlights it for visual checking in the report matrix.
     */
    private static String extractContext(String answer, String keyword) {
        if (answer == null || keyword == null || keyword.trim().isEmpty()) {
            return "";
        }
        int index = answer.toLowerCase().indexOf(keyword.toLowerCase());
        if (index == -1) {
            return "<span style='color: #ef4444; font-style: italic;'>Not found in response</span>";
        }
        
        int start = Math.max(0, index - 25);
        int end = Math.min(answer.length(), index + keyword.length() + 25);
        
        String prefix = start > 0 ? "..." : "";
        String suffix = end < answer.length() ? "..." : "";
        
        String snippet = answer.substring(start, end);
        String escapedSnippet = snippet.replace("<", "&lt;").replace(">", "&gt;");
        
        String regex = "(?i)" + Pattern.quote(keyword);
        String highlightedSnippet = escapedSnippet.replaceAll(regex, "<strong style='color: #047857; background: #dcfce7; padding: 2px 6px; border-radius: 4px; border: 1px solid #bbf7d0;'>$0</strong>");
        
        return prefix + highlightedSnippet + suffix;
    }
}
