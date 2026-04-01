package com.work.aicodehelper.ai.mcp;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.http.HttpMcpTransport;
import dev.langchain4j.mcp.client.transport.http.StreamableHttpMcpTransport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*
* 加载MCP服务的配置类
* */
@Configuration
public class McpConfig {

    @Value("${bigmodel.api-key}")
    private String apiKey;


    /*
    * MCP（Model Context Protocol）协议本身在快速演进。
        旧方式（HTTP + SSE）： 以前是 GET 请求建立 SSE 连接收消息，POST 请求发消息，也就是“双通道”。
        新方式（Streamable HTTP）： 新的规范倾向于使用更高效的流式 HTTP 传输，
        StreamableHttpMcpTransport 就是为了适配这个新标准而生的。
        * 但智谱当前的服务只支持旧版 SSE 协议
    * */
    /*
    {
      "mcpServers": {
        "zhipu-web-search-sse": {
          "url": "https://open.bigmodel.cn/api/mcp/web_search/sse?Authorization={you ak/sk}"
        }
      }
    }
    * */
    @Bean
    public McpToolProvider mcpToolProvider() {
        // 和MCP服务通知：和MCP建立连接，这里使用SSE（可以理解为通过HTTP），还可以拉下MCP的代码来启动服务command
        McpTransport transport = new HttpMcpTransport.Builder()
                .sseUrl("https://open.bigmodel.cn/api/mcp/web_search/sse?Authorization=" + apiKey)
                .logRequests(true) // if you want to see the traffic in the log
                .logResponses(true)
                .build();

        /*// 新版的不支持这个sse协议
        McpTransport transport = new StreamableHttpMcpTransport.Builder()
                .url("https://open.bigmodel.cn/api/mcp/web_search/sse?Authorization=" + apiKey) // 指定服务器的 POST 端点
                .logRequests(true)   // 可选，开启日志，查看更多信息，用于调试
                .logResponses(true)  // 可选，日志，用于调试
                .build();*/


        // 利用连接，创建一个MCP客户端，通过客户端和MCP交互
        McpClient mcpClient = new DefaultMcpClient.Builder()
                .key("MyMCPClient")
                .transport(transport)
                .build();

        // 从客户端中取到MCP提供的工具，利用工具服务
        McpToolProvider toolProvider = McpToolProvider.builder()
                .mcpClients(mcpClient)
                .build();

        return toolProvider;
    }
}
