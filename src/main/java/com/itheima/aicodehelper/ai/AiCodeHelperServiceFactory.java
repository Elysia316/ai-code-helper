package com.itheima.aicodehelper.ai;

import com.itheima.aicodehelper.tools.JavaInterviewQuestionCrawlerTool;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiCodeHelperServiceFactory {

    @Bean
    public AiCodeHelperService aiCodeHelperService(ChatLanguageModel chatModel,
                                                   ContentRetriever contentRetriever,
                                                   JavaInterviewQuestionCrawlerTool javaInterviewQuestionCrawlerTool) {
        return AiServices.builder(AiCodeHelperService.class)
                .chatLanguageModel(chatModel)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .contentRetriever(contentRetriever)
                .tools(javaInterviewQuestionCrawlerTool)
                .build();
    }
}
