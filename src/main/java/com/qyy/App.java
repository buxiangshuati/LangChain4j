package com.qyy;

import dev.langchain4j.model.openai.OpenAiChatModel;

public class App {
    public static void main(String[] args) {
        // 构建 OpenAiChatModel 实例
        OpenAiChatModel model = OpenAiChatModel
                .builder()
                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                .apiKey("sk-5a2953c279344e3b88961a4f7a3929ca")
                .modelName("qwen-plus")
                .logRequests(true)
                .logResponses(true)
                .build();


        // 使用模型进行聊天
        String response = model.chat("你是谁？");
        System.out.println(response);
    }
}
