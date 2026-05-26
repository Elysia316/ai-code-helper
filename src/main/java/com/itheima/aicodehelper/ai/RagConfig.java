package com.itheima.aicodehelper.ai;

import dev.langchain4j.community.model.dashscope.QwenEmbeddingModel;
import dev.langchain4j.community.model.dashscope.QwenModelName;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.DisabledEmbeddingModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Configuration
public class RagConfig {

    @Value("${langchain4j.community.dashscope.embedding-model.api-key:}")
    private String dashScopeApiKey;

    @Value("${langchain4j.community.dashscope.embedding-model.model-name:text-embedding-v2}")
    private String embeddingModelName;

    @Bean
    public EmbeddingModel embeddingModel() {
        if (dashScopeApiKey == null || dashScopeApiKey.isBlank()) {
            return new DisabledEmbeddingModel();
        }

        return QwenEmbeddingModel.builder()
                .apiKey(dashScopeApiKey)
                .modelName(defaultIfBlank(embeddingModelName, QwenModelName.TEXT_EMBEDDING_V2))
                .build();
    }

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        return new InMemoryEmbeddingStore<>();
    }

    @Bean
    public ContentRetriever contentRetriever(EmbeddingStore<TextSegment> embeddingStore, EmbeddingModel embeddingModel) {
        if (dashScopeApiKey == null || dashScopeApiKey.isBlank()) {
            return query -> List.of();
        }

        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(3)
                .minScore(0.6)
                .build();
    }

    @Bean
    public ApplicationRunner ingestDocs(ResourceLoader resourceLoader,
                                        EmbeddingStore<TextSegment> embeddingStore,
                                        EmbeddingModel embeddingModel) {
        return args -> {
            if (dashScopeApiKey == null || dashScopeApiKey.isBlank()) {
                return;
            }

            Path docsPath = Path.of(resourceLoader.getResource("classpath:docs").getURI());
            if (!Files.exists(docsPath)) {
                return;
            }

            List<Document> documents = FileSystemDocumentLoader.loadDocumentsRecursively(
                    docsPath,
                    new TextDocumentParser(StandardCharsets.UTF_8)
            );

            EmbeddingStoreIngestor.builder()
                    .documentSplitter(DocumentSplitters.recursive(500, 100))
                    .embeddingModel(embeddingModel)
                    .embeddingStore(embeddingStore)
                    .build()
                    .ingest(documents);
        };
    }

    private String defaultIfBlank(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
