package com.tuan.javaailangchain4j;

import com.tuan.javaailangchain4j.assistant.ChatMemoryAssistant;
import com.tuan.javaailangchain4j.assistant.XiaozhiAgent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class ToolsTest {
    @Autowired
    private ChatMemoryAssistant chatMemoryAssistant;
    @Test
    public void testTools(){
        String chat = chatMemoryAssistant.chat(1,"20+59等于多少");
        System.out.println(chat);
    }
}
