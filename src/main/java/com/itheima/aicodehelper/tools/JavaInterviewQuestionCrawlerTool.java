package com.itheima.aicodehelper.tools;

import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class JavaInterviewQuestionCrawlerTool {

    /**
     * HTTP 客户端复用同一个实例，避免每次工具调用都重复创建连接资源。
     */
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    /**
     * AI 助手可调用的工具方法。
     *
     * @param urls     需要抓取的网页地址列表，建议传入 Java 面试题、博客、题库等公开页面。
     * @param keywords 额外过滤关键词，例如 Spring、JVM、MySQL；为空时默认关注 Java 面试常见关键词。
     * @return 从网页中提取出的 Java 常见面试题摘要，返回纯文本，方便大模型继续整理和回答。
     */
    @Tool(name = "crawlJavaInterviewQuestions", value = "联网抓取公开网页中的 Java 常见面试题，并返回去重后的题目列表")
    public String crawlJavaInterviewQuestions(List<String> urls, List<String> keywords) {
        if (urls == null || urls.isEmpty()) {
            return "请提供至少一个要抓取的网页 URL。";
        }

        List<String> effectiveKeywords = normalizeKeywords(keywords);
        Set<String> questions = new LinkedHashSet<>();
        List<String> failures = new ArrayList<>();

        for (String url : urls) {
            if (url == null || url.isBlank()) {
                continue;
            }

            try {
                String html = fetch(url.trim());
                String text = cleanHtml(html);
                questions.addAll(extractQuestions(text, effectiveKeywords));
            } catch (Exception ex) {
                log.warn("Failed to crawl Java interview questions from {}", url, ex);
                failures.add(url + " -> " + ex.getMessage());
            }
        }

        if (questions.isEmpty()) {
            return "未从提供的网页中提取到明显的 Java 面试题。抓取失败信息：" + failures;
        }

        StringBuilder result = new StringBuilder("已抓取到以下 Java 常见面试题：\n");
        int index = 1;
        for (String question : questions) {
            result.append(index++).append(". ").append(question).append('\n');
        }

        if (!failures.isEmpty()) {
            result.append("\n部分网页抓取失败：\n");
            for (String failure : failures) {
                result.append("- ").append(failure).append('\n');
            }
        }

        return result.toString();
    }

    /**
     * 标准化过滤关键词。默认关键词覆盖 Java 后端面试中最常见的主题。
     */
    private List<String> normalizeKeywords(List<String> keywords) {
        if (keywords == null || keywords.isEmpty()) {
            return List.of("Java", "JVM", "Spring", "MySQL", "Redis", "并发", "线程", "集合", "面试");
        }

        return keywords.stream()
                .filter(keyword -> keyword != null && !keyword.isBlank())
                .map(String::trim)
                .toList();
    }

    /**
     * 下载网页 HTML。这里限制了超时时间和 User-Agent，降低被网站拒绝的概率。
     */
    private String fetch(String url) throws IOException, InterruptedException, URISyntaxException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(url))
                .timeout(Duration.ofSeconds(15))
                .header("User-Agent", "Mozilla/5.0 JavaInterviewQuestionCrawler")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("HTTP " + response.statusCode());
        }
        return response.body();
    }

    /**
     * 将 HTML 粗略清洗为可检索文本。
     * 这里不用额外 HTML 解析库，保持项目依赖简单；如果后续要做复杂抽取，可替换为 Jsoup。
     */
    private String cleanHtml(String html) {
        return html
                .replaceAll("(?is)<script.*?>.*?</script>", " ")
                .replaceAll("(?is)<style.*?>.*?</style>", " ")
                .replaceAll("(?is)<[^>]+>", "\n")
                .replace("&nbsp;", " ")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&")
                .replaceAll("[ \\t\\x0B\\f\\r]+", " ")
                .replaceAll("\\n{2,}", "\n")
                .trim();
    }

    /**
     * 从清洗后的文本中提取疑似面试题。
     * 判断逻辑偏保守：必须包含问号/编号题目形态，并且命中至少一个 Java 相关关键词。
     */
    private List<String> extractQuestions(String text, List<String> keywords) {
        Set<String> result = new LinkedHashSet<>();
        Pattern questionPattern = Pattern.compile("(?m)(?:^|\\n)\\s*(?:\\d+[.、)]\\s*)?([^\\n]{8,120}?[？?])");
        Matcher matcher = questionPattern.matcher(text);

        while (matcher.find()) {
            String question = normalizeQuestion(matcher.group(1));
            if (containsKeyword(question, keywords)) {
                result.add(question);
            }
        }

        return new ArrayList<>(result);
    }

    /**
     * 统一题目文本格式，避免同一题因空格差异重复出现。
     */
    private String normalizeQuestion(String question) {
        return question
                .replaceAll("\\s+", " ")
                .replace("？", "?")
                .trim();
    }

    /**
     * 判断题目是否命中 Java 面试相关关键词。
     */
    private boolean containsKeyword(String question, List<String> keywords) {
        String lowerQuestion = question.toLowerCase();
        for (String keyword : keywords) {
            if (lowerQuestion.contains(keyword.toLowerCase())) {
                return true;
            }
        }
        return false;
    }
}
