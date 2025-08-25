package com.qyy.aiservice;

import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import reactor.core.publisher.Flux;

//AiService只需要通过声明式的注解方式 即可进行配置
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,//表示手动装配
        chatModel = "openAiChatModel",//指定模型
        streamingChatModel = "openAiStreamingChatModel",//指定流式模型
//        chatMemory = "chatMemory", //指定会话记忆
        chatMemoryProvider = "chatMemoryProvider", //指定会话记忆提供者
        contentRetriever = "contentRetriever" //指定内容检索器
)
public interface MyService {
    // 定义一个方法，用于处理聊天消息
    public String chat(String msg);

    // 使用系统消息注解 来定义一些规则
//    @SystemMessage("你是专属于Qian的助手，名字为帝无双，专注于java开发")
//    public Flux<String> fluxChat(String msg);

    // 使用系统消息注解 来定义一些规则
    @SystemMessage(fromResource = "system.txt") // 从资源文件加载系统消息
    public Flux<String> fluxChatSpe(@MemoryId String memoryId,@UserMessage String msg);



}
