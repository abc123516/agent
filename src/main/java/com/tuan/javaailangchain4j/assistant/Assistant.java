package com.tuan.javaailangchain4j.assistant;

import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,chatModel = "openAiChatModel") // 创建一个AI服务,指定用openai的对话模型
public interface Assistant {
    String chat(String useMessgae);
}
