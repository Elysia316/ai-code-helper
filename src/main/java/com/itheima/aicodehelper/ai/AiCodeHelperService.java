package com.itheima.aicodehelper.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

import java.util.List;

public interface AiCodeHelperService {

    @SystemMessage(fromResource = "prompts/ai-code-helper-system-prompt.txt")
    String chat(@UserMessage String message);

    @SystemMessage(fromResource = "prompts/ai-code-helper-system-prompt.txt")
    @UserMessage("""
            请根据用户输入提取姓名，并给出一份编程学习建议。
            用户输入：{{message}}
            """)
    LearningAdvice chatForLearningAdvice(String message);

    record LearningAdvice(String name, List<String> suggestions) {
    }
}
