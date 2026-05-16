package com.tuan.javaailangchain4j.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.ToolMemoryId;
import org.springframework.stereotype.Component;

@Component // 注册为Spring Bean
public class CalculatorTools {
    @Tool(name="add",value="返回两数之和")
    double sum(
               @ToolMemoryId int memoryId,
               @P(value = "参数1",required = true)double a,
               @P(value = "参数2",required = true) double b){
        System.out.println("memoryId:"+memoryId);// 打印会话ID
        return a+b;
    }
    @Tool(name="平方根",value="返回一个数的平方根")
    double squareRoot(double a){
        return Math.sqrt(a);
    }
}
