package com.work.aicodehelper.ai.model;


import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import jakarta.annotation.Resource;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
// 从配置文件中读取
@ConfigurationProperties(prefix = "langchain4j.community.dashscope.chat-model")
@Data
public class QwenModelConfig {

    private String modelName;

    private String apiKey;

    // 使用自己定义的监听器
    @Resource
    private ChatModelListener chatModelListener;

    @Bean
    public ChatModel myQwenModel() {
        QwenChatModel myQwenModel = QwenChatModel.builder()
                .modelName(modelName)
                .apiKey(apiKey)
                .listeners(List.of(chatModelListener))
                .build();
        return myQwenModel;
    }
}
