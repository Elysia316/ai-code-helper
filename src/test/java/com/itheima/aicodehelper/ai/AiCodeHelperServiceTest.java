package com.itheima.aicodehelper.ai;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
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
    void chatWithRag(){
        String result = aiCodeHelperService.chat("怎么学习java，有什么常见的面试题?");
        System.out.println(result);
    }

    @Test
    void chatWithTools(){
        String result = aiCodeHelperService.chat("怎么学习java，有什么常见的面试题?");
        System.out.println(result);
    }
}
