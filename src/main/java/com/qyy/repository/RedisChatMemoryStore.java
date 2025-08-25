package com.qyy.repository;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class RedisChatMemoryStore implements ChatMemoryStore {

    @Autowired
    private StringRedisTemplate redisTemplate;

    // 获取会话消息
    @Override
    public List<ChatMessage> getMessages(Object memoryId) {

        String json = redisTemplate.opsForValue().get(memoryId);
        // 又需要把json转换为list
        List<ChatMessage> list = ChatMessageDeserializer.messagesFromJson(json);
        return list;
    }

    // 更新会话
    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> list) {
        // 1 把list转换为JSON数据类型
        String json = ChatMessageSerializer.messagesToJson(list);
        //2 存到Redis中
        // 并且设置过期时间为1天
        redisTemplate.opsForValue()
                .set(memoryId.toString(), json, Duration.ofDays(1));

    }

    @Override
    public void deleteMessages(Object memoryId) {
        // 删除会话
        redisTemplate.delete(memoryId.toString());
    }
}
