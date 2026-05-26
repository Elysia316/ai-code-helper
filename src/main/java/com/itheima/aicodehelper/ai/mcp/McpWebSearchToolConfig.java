package com.itheima.aicodehelper.ai.mcp;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.http.HttpMcpTransport;
import dev.langchain4j.service.tool.ToolProvider;
import dev.langchain4j.service.tool.ToolProviderResult;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Duration;

@Configuration
@EnableConfigurationProperties(McpWebSearchProperties.class)
public class McpWebSearchToolConfig {

    /**
     * 创建智谱 Web Search Prime MCP ToolProvider。
     * 配置未启用或 API Key 为空时返回空工具提供器，保证本地开发无需密钥也能启动项目。
     */
    @Bean
    public ToolProvider webSearchToolProvider(McpWebSearchProperties properties) {
        if (!properties.isEnabled() || properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            return request -> ToolProviderResult.builder().build();
        }

        McpClient client = new DefaultMcpClient.Builder()
                .clientName("ai-code-helper")
                .clientVersion("1.0.0")
                .toolExecutionTimeout(Duration.ofSeconds(30))
                .transport(createZhipuTransport(properties))
                .build();

        return McpToolProvider.builder()
                .mcpClients(client)
                .failIfOneServerFails(false)
                .build();
    }

    /**
     * 构建智谱 MCP SSE Transport。
     * 智谱兼容 SSE 地址使用 Authorization 查询参数传递 API Key。
     */
    private HttpMcpTransport createZhipuTransport(McpWebSearchProperties properties) {
        String sseUrl = UriComponentsBuilder.fromUriString(properties.getSseUrl())
                .queryParam("Authorization", properties.getApiKey())
                .build()
                .toUriString();

        return new HttpMcpTransport.Builder()
                .sseUrl(sseUrl)
                .timeout(Duration.ofSeconds(30))
                .logRequests(true)
                .logResponses(true)
                .build();
    }
}
