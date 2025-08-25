package com.qyy.config;

import com.qyy.aiservice.MyService;
import com.qyy.repository.RedisChatMemoryStore;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class CommonConfig {

    @Autowired
    private OpenAiChatModel model;

    @Autowired
    private EmbeddingModel embeddingModel;

    @Autowired
    private ChatMemoryStore redisChatMemoryStore;

    // 构建会话记忆对象
    @Bean
    public ChatMemory chatMemory() {
        MessageWindowChatMemory memory = MessageWindowChatMemory
                .builder()
                .maxMessages(10) // 设置最大窗口大小
                .build();
        return memory;
    }

    // 构建会话记忆创建者 用于记忆隔离
    @Bean
    public ChatMemoryProvider chatMemoryProvider() {
        ChatMemoryProvider chatMemoryProvider = new ChatMemoryProvider() {
            @Override
            public ChatMemory get(Object objectId) {
                // 这里可以根据chatId返回不同的ChatMemory实例
                return MessageWindowChatMemory
                        .builder()
                        .id(objectId)
                        .maxMessages(20)
                        .chatMemoryStore(redisChatMemoryStore) // 使用Redis存储
                        .build();
            }
        };
        return chatMemoryProvider;
    }

    // 构建向量数据库操作
    @Bean
    public EmbeddingStore emStore() {
        // 加载文件
//        List<Document> docs = ClassPathDocumentLoader.loadDocuments("content");
        // 加载文件夹下的所有文件
//        List<Document> docs = FileSystemDocumentLoader.loadDocuments("E:\\project\\lanchain4j-Demo\\src\\main\\resources\\content");

        List<Document> docs = ClassPathDocumentLoader.loadDocuments("content", new ApachePdfBoxDocumentParser());

       // 构建向量数据库
        InMemoryEmbeddingStore store = new InMemoryEmbeddingStore<>();


        // 构建文档分割器
        // 参数分别代表 最大长度 重叠长度
        DocumentSplitter ds = DocumentSplitters.recursive(1000, 100);

        // 构建一个EmbeddingStoreIngestor对象 完成数据的切割 向量化
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .embeddingStore(store) //指定向量数据库
                .documentSplitter(ds) //指定文档切割器
                .embeddingModel(embeddingModel  ) //指定向量化模型
                .build();

        ingestor.ingest(docs); // 执行数据的切割 向量化 存储

        return store;
    }

    // 检索相关操作
    @Bean
    public ContentRetriever contentRetriever(EmbeddingStore store) {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(store) //指定向量数据库
                .minScore(0.6) //指定最小分数
                .maxResults(3) //指定返回前3条
                .embeddingModel(embeddingModel) //指定向量化模型
                .build();
    }



//    传统方式 通过创建代理对象等
//
//    @Bean
//    public MyService myService() {
//        // 借助AiService 创建代理对象
//        MyService service = AiServices.builder(MyService.class)
//                .chatModel(model)
//                .build();
//        return service;
//    }
}
