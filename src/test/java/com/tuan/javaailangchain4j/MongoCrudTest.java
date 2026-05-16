package com.tuan.javaailangchain4j;

import com.tuan.javaailangchain4j.pojo.ChatMessages;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

@SpringBootTest
public class MongoCrudTest {

    @Autowired
    private MongoTemplate mongoTemplate;

    //测试插入
    @Test
    public void testInsert(){
        ChatMessages chatMessages = new ChatMessages();
        chatMessages.setContent("我是安安");
        mongoTemplate.insert(chatMessages);

    }
    //测试修改
    @Test
    public void testUpdate(){
        //查询条件
        Criteria criteria = Criteria.where("_id").is("69e1a39e1ba07c3862e0f8d9");
        Query query = new Query(criteria);
        Update update = new Update();
        update.set("content", "新的聊天记录列表");
        //修改或新增
        mongoTemplate.upsert(query, update, ChatMessages.class);

    }
    //测试查询
    @Test
    public void testFind(){
        //查询条件

        ChatMessages chatMessages = mongoTemplate.findById("69e1a39e1ba07c3862e0f8d9", ChatMessages.class);
        System.out.println(chatMessages);
    }
//测试删除
    @Test
    public void testDelete(){
        //查询条件
        Criteria criteria = Criteria.where("_id").is("69e1a39e1ba07c3862e0f8d9");
        Query query = new Query(criteria);
        mongoTemplate.remove(query, ChatMessages.class);
    }


}
