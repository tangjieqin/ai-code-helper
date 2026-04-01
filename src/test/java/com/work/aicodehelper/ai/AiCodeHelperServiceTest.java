package com.work.aicodehelper.ai;

import dev.langchain4j.service.Result;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AiCodeHelperServiceTest {

    @Resource
    private AiCodeHelperService aiCodeHelperService;

    @Test
    void chat() {
        String result = aiCodeHelperService.chat("你好，我是程序员tang");
        System.out.println(result);
    }

    @Test
    void chatWithMemory() {
        String result = aiCodeHelperService.chat("你好，我是程序员tang");
        System.out.println(result);
        result = aiCodeHelperService.chat("你好，我是谁来着");
        System.out.println(result);
    }

    @Test
    void chatForReport() {
        String userMessage = "你好，我是程序员tang，学习两年半，请帮我制定学习报告";
        AiCodeHelperService.Report report = aiCodeHelperService.chatForReport(userMessage);
        System.out.println(report);
    }

    @Test
    void chatWithRag() {
        String userMessage = "你好，我是程序员tang，学习Java两年，总结一些面试题";
        Result result = aiCodeHelperService.chatWithRag(userMessage);
        System.out.println(result.sources());
        System.out.println(result.content());
    }

    @Test
    void chatWithTools() {
        String result = aiCodeHelperService.chat("有哪些常见的计算机网络面试题");
        System.out.println(result);
    }

    @Test
    void chatWithMCP() {
        String result = aiCodeHelperService.chat("什么是鱼皮编程导航？");
        System.out.println(result);
    }

    @Test
    void chatWithGuardrali() {
        String result = aiCodeHelperService.chat("catch is kill");
        System.out.println(result);
    }

}