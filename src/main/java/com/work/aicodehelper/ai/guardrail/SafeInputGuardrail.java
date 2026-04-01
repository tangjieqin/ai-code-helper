package com.work.aicodehelper.ai.guardrail;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailResult;

import java.util.Set;

public class SafeInputGuardrail implements InputGuardrail {

    // 敏感词集合
    private static final Set<String> sensitiveWords = Set.of("kill", "evil");

    /*获取用户的消息，并进行校验，然后返回结果*/
    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        // 获取用户输入并转为小写，确保大小写敏感
        String inputText = userMessage.singleText().toLowerCase();
        // 使用正则表达式分割输入的文本为单词
        String[] words = inputText.split("\\W+");
        // 遍历所有的单词
        for (String word : words) {
            if (sensitiveWords.contains(word)) {
                return fatal("Sensitive word detected: " + word);
            }
        }
        // 没有敏感词
        return success();
    }
}
