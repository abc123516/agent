package com.tuan.javaailangchain4j.assistant;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,
        chatModel = "qwenChatModel",
        chatMemory = "chatMemory",      //chatMemory必须注入到IOC容器中
        chatMemoryProvider = "chatMemoryProvider",
        tools="calculatorTools"//配置Tools


)
public interface ChatMemoryAssistant {
    // 在 @AiService 的声明式装配模式下，chatMemory 需要是 Spring 容器中的 Bean，
// 因为 @AiService 通过 Bean 名称/类型从容器中解析依赖；
// 如果是手动 AiServices.builder(...) 创建，则可以直接传普通对象实例，不必声明为 Bean。
//    MessageWindowChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(20);
    @SystemMessage("你是我的爱人，回答问题请用撒娇语气回答，今天是{{current_date}}")
    @UserMessage("你是我的好朋友，回答问题请加一些表情符号。{{UserMessage}}")
    String chat(@MemoryId Integer memoryId, @V("UserMessage") String message);
}
