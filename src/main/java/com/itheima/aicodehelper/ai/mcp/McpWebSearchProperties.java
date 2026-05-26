package com.itheima.aicodehelper.ai.mcp;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ai-code-helper.mcp.web-search")
public class McpWebSearchProperties {

    /**
     * 是否启用智谱 Web Search MCP 工具。
     * 本地没有配置智谱 API Key 前保持 false，避免应用启动时连接远程 MCP 服务失败。
     */
    private boolean enabled;

    /**
     * 智谱 API Key。
     * 当前 LangChain4j MCP HTTP Transport 版本不能设置 Authorization header，
     * 因此这里会拼接到智谱兼容 SSE 地址的 Authorization 查询参数中。
     */
    private String apiKey;

    /**
     * 智谱 Web Search Prime MCP SSE 地址。
     * 一般无需修改，预留出来是为了兼容智谱后续地址变更或私有代理地址。
     */
    private String sseUrl = "https://open.bigmodel.cn/api/mcp/web_search_prime/sse";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getSseUrl() {
        return sseUrl;
    }

    public void setSseUrl(String sseUrl) {
        this.sseUrl = sseUrl;
    }
}
