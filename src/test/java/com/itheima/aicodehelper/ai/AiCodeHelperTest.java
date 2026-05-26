package com.itheima.aicodehelper.ai;

import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AiCodeHelperTest {

    @Resource
    private AiCodeHelper aiCodeHelper;

    @Test
    void chat() {
        String input = "你好，我是程序员。";
        String result = aiCodeHelper.chat(input);

        Assertions.assertNotNull(result);
        Assertions.assertFalse(result.isBlank());
        System.out.println("AI真实回复: " + result);
    }

    @Test
    void chatWithUserMessage() {
        UserMessage userMessage = UserMessage.from(
                TextContent.from("请描述这张图片"),
                ImageContent.from("https://www.codefather.cn/logo.png")
        );

        String result = aiCodeHelper.chatwithMessage(userMessage);

        Assertions.assertNotNull(result);
        Assertions.assertFalse(result.isBlank());
        System.out.println("AI多模态回复: " + result);
    }
}
