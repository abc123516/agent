package com.tuan.javaailangchain4j.controller;

import com.tuan.javaailangchain4j.assistant.XiaozhiAgent;
import com.tuan.javaailangchain4j.pojo.ChatForm;
import com.tuan.javaailangchain4j.pojo.ChatMessages;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.UserMessage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Tag(name = "硅谷小智")
@RestController
@RequestMapping("/xiaozhi")
public class xiaozhiController {
    @Autowired
    private XiaozhiAgent xiaozhiAgent;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Operation(summary = "对话")
    @PostMapping(value="/chat",produces = "text/stream;charset=utf-8")
    public Flux<String> chat(@RequestBody ChatForm chatForm){
        return xiaozhiAgent.chat(chatForm.getMemoryId(), chatForm.getMessage());
    }

    @Operation(summary = "导出会话记录")
    @GetMapping("/export/{memoryId}")
    public ResponseEntity<byte[]> exportChat(@PathVariable String memoryId) {
        Criteria criteria = Criteria.where("memoryId").is(memoryId);
        ChatMessages chatMessages = mongoTemplate.findOne(new Query(criteria), ChatMessages.class);

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("  硅谷小智 - 会话记录\n");
        sb.append("  会话ID: ").append(memoryId).append("\n");
        sb.append("  导出时间: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        sb.append("========================================\n\n");

        if (chatMessages != null) {
            List<ChatMessage> messages = ChatMessageDeserializer.messagesFromJson(chatMessages.getContent());
            for (ChatMessage msg : messages) {
                String role = switch (msg.type()) {
                    case USER -> "患者";
                    case AI -> "硅谷小智";
                    case SYSTEM -> "系统";
                    default -> msg.type().name();
                };
                sb.append("【").append(role).append("】\n");
                String text = "";
                if (msg instanceof UserMessage) {
                    text = ((UserMessage) msg).singleText();
                } else if (msg instanceof AiMessage) {
                    text = ((AiMessage) msg).text();
                } else {
                    text = msg.toString();
                }
                sb.append(text).append("\n\n");
            }
        } else {
            sb.append("（该会话暂无记录）\n");
        }

        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=chat-" + memoryId + ".txt")
                .contentType(MediaType.TEXT_PLAIN)
                .body(bytes);
    }
}
