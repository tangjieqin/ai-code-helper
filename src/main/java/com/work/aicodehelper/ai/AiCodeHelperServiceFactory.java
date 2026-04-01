package com.work.aicodehelper.ai;

import com.work.aicodehelper.ai.tools.InterviewQuestionsTool;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//  使用工厂类来创建这个service接口的实现类
@Configuration  // 配置类这样可以创建Bean
public class AiCodeHelperServiceFactory {

    @Resource
    private ChatModel myQwenModel;  // 注入大模型

    @Resource
    private ContentRetriever contentRetriever;

    @Resource
    private McpToolProvider mcpToolProvider;

    // 使用流式对话模型
    @Resource
    private StreamingChatModel qwenStreamingChatModel;

    /*// 声明一个服务
    @Bean
    public AiCodeHelperService aiCodeHelperService() {
        // 会话记忆: 条数
        ChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(10);
        // 构造 AI Service
        AiCodeHelperService aiCodeHelperService = AiServices.builder(AiCodeHelperService.class)
                .chatModel(qwenChatModel)
                .chatMemory(chatMemory)
//                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.withMaxMessages(10))
                .build();
        return aiCodeHelperService;
        // 使用AiService这个接口创建服务，使用的是反射、动态代理
        //return AiServices.create(AiCodeHelperService.class, qwenChatModel);
    }*/

    // 声明一个服务：使用Rag
    @Bean
    public AiCodeHelperService aiCodeHelperService() {
        // 会话记忆: 条数
        ChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(10);
        // 构造 AI Service
        AiCodeHelperService aiCodeHelperService = AiServices.builder(AiCodeHelperService.class)
                .chatModel(myQwenModel)
                .streamingChatModel(qwenStreamingChatModel) // 流式输出
                .chatMemory(chatMemory)
                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.withMaxMessages(10))  // 每个会话独立存储
                .contentRetriever(contentRetriever) // RAG检索增强生成
                .tools(new InterviewQuestionsTool())  // 工具调用
                .toolProvider(mcpToolProvider)  // MCP 工具调用
                .build();
        return aiCodeHelperService;
    }

}
