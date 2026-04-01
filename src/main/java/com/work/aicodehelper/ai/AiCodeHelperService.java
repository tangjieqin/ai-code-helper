package com.work.aicodehelper.ai;

import com.work.aicodehelper.ai.guardrail.SafeInputGuardrail;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;
import reactor.core.publisher.Flux;

import java.util.List;

//@AiService
@InputGuardrails({SafeInputGuardrail.class})
public interface AiCodeHelperService {

    // 流式返回:每个用户单独的会话
    @SystemMessage(fromResource = "system-prompt.txt")
    Flux<String> chatStream(@MemoryId int memoryId, @UserMessage String userMessage);

    @SystemMessage(fromResource = "system-prompt.txt")
    String chat(String userMessage);


    /*@SystemMessage(fromResource = "system-prompt.txt")
    String chat(@MemoryId int memoryId,  String userMessage);*/

    // 生成一个学习报告
    @SystemMessage(fromResource = "system-prompt.txt")
    Report chatForReport(String userMessage);


    // java 的 report属性，像写方法一样，定义一个类——学习报告， 把report当作一个类
    // 定义Report生成的格式：String name, List<String> suggestionList
    record Report(String name, List<String> suggestionList){};


    // 显示回答来源
    @SystemMessage(fromResource = "system-prompt.txt")
    Result<String> chatWithRag(String userMessage);


}
