package com.itheima.aicodehelper.ai;

import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.tool.ToolProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiCodeHelperServiceFactory {

    @Bean
    public AiCodeHelperService aiCodeHelperService(ChatLanguageModel chatModel,
                                                   ContentRetriever contentRetriever,
                                                   ToolProvider aiToolProvider) {
        return AiServices.builder(AiCodeHelperService.class)
                .chatLanguageModel(chatModel)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .contentRetriever(contentRetriever)
                .toolProvider(aiToolProvider)
                .build();
    }
}
