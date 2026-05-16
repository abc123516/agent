package com.tuan.javaailangchain4j.pojo;

import lombok.Data;

@Data
public class ChatForm {
    private Long memoryId;//会话ID
    private String message;///用户问题
}
