package com.tuan.javaailangchain4j.config;

import com.tuan.javaailangchain4j.store.MongChatMemoryStore;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MemoryChatAssistantConfig {

    @Autowired
    private MongChatMemoryStore mongChatMemoryStore;

    @Bean
    ChatMemory chatMemory(){
        return MessageWindowChatMemory.withMaxMessages(20);
    }

    @Bean
    ChatMemoryProvider chatMemoryProvider(){
        return memoryId->MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(20)
                .chatMemoryStore(mongChatMemoryStore) // 配置持久化对象
                .build();
    }

}
