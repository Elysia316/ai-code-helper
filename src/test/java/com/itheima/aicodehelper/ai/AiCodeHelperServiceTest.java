package com.itheima.aicodehelper.ai;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        // deepseek-v4-flash 在 thinking 模式下要求工具调用第二轮请求带回 reasoning_content，
        // 当前 LangChain4j OpenAI 适配器不会自动回传该字段，因此 MCP 工具测试使用普通对话模型。
        "langchain4j.open-ai.chat-model.model-name=deepseek-chat"
})
class AiCodeHelperServiceTest {

    @Resource
    private AiCodeHelperService aiCodeHelperService;

    @Test
    void chatForLearningAdvice() {
        AiCodeHelperService.LearningAdvice result = aiCodeHelperService.chatForLearningAdvice(
                "我叫小明，刚开始学习 Java，目标是找一份后端开发工作。"
        );

        Assertions.assertNotNull(result);
        Assertions.assertNotNull(result.name());
        Assertions.assertFalse(result.name().isBlank());
        Assertions.assertNotNull(result.suggestions());
        Assertions.assertFalse(result.suggestions().isEmpty());
        System.out.println("姓名: " + result.name());
        System.out.println("学习建议: " + result.suggestions());
    }

    @Test
    void chatWithRag() {
        String result = aiCodeHelperService.chat("怎么学习 Java？有哪些常见的面试题？");
        Assertions.assertNotNull(result);
        Assertions.assertFalse(result.isBlank());
        System.out.println(result);
    }

    @Test
    void chatWithTools() {
        String result = aiCodeHelperService.chat("帮我抓取并整理一些 Java 常见面试题。");
        Assertions.assertNotNull(result);
        Assertions.assertFalse(result.isBlank());
        System.out.println(result);
    }

    @Test
    void chatWithMcp() {
        String result = aiCodeHelperService.chat("请联网搜索并总结最近的时政热点新闻。");
        Assertions.assertNotNull(result);
        Assertions.assertFalse(result.isBlank());
        System.out.println(result);
    }
}
