package com.tuan.javaailangchain4j.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document("chat_message")  // 映射到MongDB文档, 名称为chat_message
public class ChatMessages {

    //唯一标识，映射到MongDB文档的——id字段
    @Id
    private ObjectId messageId;
   // 会话id
    private String memoryId;

    private String content;// 内容
}
