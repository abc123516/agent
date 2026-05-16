# 🏥 硅谷小智 — 北京协和医院 AI 智能客服

基于 **Spring Boot 3 + langchain4j** 构建的医疗 AI 智能体，面向北京协和医院，提供 AI 分诊、预约挂号、排队签到、知识库问答等全流程伴诊服务。

## ✨ 核心功能

### 🤖 AI 对话
- 基于**阿里云百炼（通义千问 Qwen）**大模型的流式对话
- 支持多轮对话上下文记忆，跨会话隔离
- 系统提示词可定制（医疗顾问角色扮演）

### 📅 预约挂号
| 工具 | 说明 |
|------|------|
| 查询排班表 | 按日期/科室查询医生排班 |
| 查询号源 | 实时查询科室/医生的剩余号源 |
| 预约挂号 | 校验排班后创建预约记录 |
| 取消预约 | 按条件取消已有预约 |

### 🪧 排队签到
| 工具 | 说明 |
|------|------|
| 签到取号 | 到院签到，自动分配排队号码 |
| 查询排队进度 | 查看科室整体叫号进度 |
| 查询我的排队号 | 查看自己的排队位置和预计等候时间 |
| 过号重排 | 过号后重新排队 |

### 📚 RAG 知识库检索
- 基于 MongoDB Atlas 向量存储 + DashScope text-embedding-v3 嵌入模型
- 支持 Markdown 文档的自动向量化和检索增强生成
- 知识库内容：医院信息、科室介绍、专科详情

### 📤 会话导出
- 一键导出当前会话记录为 TXT 文件

### 🎨 前端聊天界面
- 现代化响应式聊天 UI
- 流式 SSE 输出实时渲染
- Markdown 格式支持
- 消息复制、会话管理

## 🏗️ 技术栈

| 分类 | 技术 |
|------|------|
| 框架 | Spring Boot 3.4.3、Java 17 |
| AI 框架 | langchain4j 1.0.0-beta3 |
| 大模型 | 阿里云百炼 DashScope（qwen-max / qwen3-max / qwen-plus） |
| 嵌入模型 | DashScope text-embedding-v3 |
| 向量存储 | MongoDB Atlas |
| 关系数据库 | MySQL 8.0 + MyBatis-Plus 3.5.7 |
| 文档数据库 | MongoDB（本地 — 聊天记忆） |
| 响应式 | Spring WebFlux + langchain4j-reactor |
| API 文档 | SpringDoc OpenAPI 2.5.0 |
| 前端 | 原生 HTML/CSS/JS（零依赖） |
| 构建工具 | Maven |

## 📁 项目结构

```
java-ai-langchain4j/
├── pom.xml
├── src/main/
│   ├── java/com/tuan/javaailangchain4j/
│   │   ├── JavaAiLangchain4jApplication.java    # Spring Boot 入口
│   │   ├── assistant/
│   │   │   ├── Assistant.java                   # 基础 AI 服务（OpenAI）
│   │   │   ├── ChatMemoryAssistant.java         # 带记忆的 AI 服务
│   │   │   └── XiaozhiAgent.java                # 主智能体（流式 + 工具 + RAG）
│   │   ├── config/
│   │   │   ├── CorsConfig.java                  # CORS 跨域配置
│   │   │   ├── MemoryChatAssistantConfig.java   # 聊天记忆配置
│   │   │   └── XiaozhiAgentConfig.java          # RAG / 向量存储 / 内容检索器配置
│   │   ├── controller/
│   │   │   └── xiaozhiController.java           # REST API（chat + export）
│   │   ├── mapper/
│   │   │   ├── AppointmentMapper.java           # 预约表 Mapper
│   │   │   ├── DoctorScheduleMapper.java        # 排班表 Mapper
│   │   │   └── QueueRecordMapper.java           # 排队表 Mapper
│   │   ├── pojo/
│   │   │   ├── Appointment.java                 # 预约实体
│   │   │   ├── ChatForm.java                    # 对话请求 DTO
│   │   │   ├── ChatMessages.java                # MongoDB 对话文档
│   │   │   ├── DoctorSchedule.java              # 排班实体
│   │   │   └── QueueRecord.java                 # 排队记录实体
│   │   ├── service/
│   │   │   ├── AppointmentService.java
│   │   │   ├── DoctorScheduleService.java
│   │   │   ├── QueueRecordService.java
│   │   │   └── impl/
│   │   │       ├── AppointmentServiceImpl.java
│   │   │       ├── DoctorScheduleServiceImpl.java
│   │   │       └── QueueRecordServiceImpl.java
│   │   ├── store/
│   │   │   └── MongChatMemoryStore.java         # MongoDB 聊天记忆存储
│   │   └── tools/
│   │       ├── AppointmentTools.java            # 8 个业务工具（挂号 + 排队）
│   │       └── CalculatorTools.java             # 示例工具（加法、平方根）
│   ├── resources/
│   │   ├── application.properties               # 应用配置
│   │   ├── zhaozhi-prompt-template.txt          # 智能体系统提示词
│   │   └── com/tuan/javaailangchain4j/mapper/
│   └── frontend/
│       ├── index.html                           # 聊天界面
│       ├── style.css                            # 样式
│       ├── app.js                               # 前端逻辑
│       └── server.js                            # 开发用 Node 代理
└── src/test/
    └── java/com/tuan/javaailangchain4j/
        ├── JavaAiLangchain4jApplicationTests.java  # 集成测试
        ├── MongoCrudTest.java                      # MongoDB 测试
        ├── ToolsTest.java                          # 工具调用测试
        ├── RAGTest.java                            # RAG 向量化测试
        └── AppointmentServiceTest.java             # 预约 CRUD 测试
```

## 🚀 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- MongoDB 4.0+（本地实例）
- MongoDB Atlas 账号（云向量存储）

### 1. 克隆项目

```bash
git clone https://github.com/abc123516/java-ai-langchain4j.git
cd java-ai-langchain4j
```

### 2. 配置环境变量

```bash
# 阿里云百炼 API Key（必填）
export DASH_SCOPE_API_KEY=sk-xxxxxxxxxxxx

# MongoDB Atlas 密码（必填）
export ATLAS_DB_PASSWORD=your_password
```

### 3. 创建数据库表

MySQL 数据库 `guiguxiaozhi`：

```sql
CREATE DATABASE IF NOT EXISTS guiguxiaozhi DEFAULT CHARSET utf8mb4;

USE guiguxiaozhi;

-- 医生排班表
CREATE TABLE doctor_schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    department VARCHAR(50) NOT NULL,
    doctor_name VARCHAR(50) NOT NULL,
    date VARCHAR(20) NOT NULL,
    time VARCHAR(20) NOT NULL,
    max_capacity INT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 预约表
CREATE TABLE appointment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    id_card VARCHAR(18) NOT NULL,
    department VARCHAR(50) NOT NULL,
    date VARCHAR(10) NOT NULL,
    time VARCHAR(10) NOT NULL,
    doctor_name VARCHAR(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 排队记录表
CREATE TABLE queue_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    id_card VARCHAR(18) NOT NULL,
    appointment_id BIGINT,
    department VARCHAR(50),
    doctor_name VARCHAR(50),
    date VARCHAR(10),
    time_period VARCHAR(10),
    queue_number INT NOT NULL,
    status VARCHAR(20) DEFAULT 'WAITING',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_dept_date_period (department, date, time_period),
    INDEX idx_user_card (username, id_card)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入测试排班数据
INSERT INTO doctor_schedule (department, doctor_name, date, time, max_capacity) VALUES
('神经内科', '赵医生', '2026-05-16', '上午', 25),
('心血管内科', '张教授', '2026-05-16', '上午', 25),
('消化内科', '李主任', '2026-05-16', '上午', 20),
-- ... 更多科室请按需添加
;
```

MongoDB 会自动创建 `chat_memory_db` 数据库和 `chat_message` 集合，无需手动建表。

### 4. 准备知识库文档

将 Markdown 格式的医疗知识文档放在指定路径（默认 `E:/konwledge/`），如：
- `医院信息.md`
- `科室信息.md`
- `神经内科.md`

首次启动时设置 `app.rag.reingest=true` 自动向量化入库。

### 5. 启动应用

```bash
mvn spring-boot:run
```

应用启动后访问：
- 聊天界面：`http://localhost:8080`（需部署前端）
- API 文档：`http://localhost:8080/swagger-ui.html`

### 6. 测试 API

```bash
# 发起对话
curl -X POST http://localhost:8080/xiaozhi/chat \
  -H "Content-Type: application/json" \
  -d '{"memoryId":1, "message":"你好，我想查询神经内科今天的号源"}'

# 导出会话
curl http://localhost:8080/xiaozhi/export/1
```

## 📡 API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/xiaozhi/chat` | 流式对话（SSE） |
| GET | `/xiaozhi/export/{memoryId}` | 导出会话记录 |

### POST /xiaozhi/chat

```json

{
  "memoryId": 1,
  "message": "我想预约神经内科赵医生明天上午的号"
}

```

### GET /xiaozhi/export/{memoryId}

返回格式化的 TXT 文件，包含完整对话记录，可直接下载。

## 🔧 核心配置

```properties
# LLM 模型
langchain4j.community.dashscope.chat-model.model-name=qwen-max
langchain4j.community.dashscope.streaming-chat-model.model-name=qwen-plus
langchain4j.community.dashscope.embedding-model.model-name=text-embedding-v3

# OpenAI 兼容模式（qwen3-max）
langchain4j.open-ai.chat-model.base-url=https://dashscope.aliyuncs.com/compatible-mode/v1
langchain4j.open-ai.chat-model.model-name=qwen3-max

# 聊天记忆窗口大小（在 XiaozhiAgentConfig 中配置）
# maxMessages=20

# RAG 文档重摄入
app.rag.reingest=false

# MongoDB Atlas 向量存储
app.atlas.uri=mongodb+srv://...
app.atlas.database=ai_agent
```

## 🧪 运行测试

```bash
mvn test
```

测试覆盖：
- LLM 连接与对话
- 聊天记忆持久化与多会话隔离
- 工具调用（CalculatorTools）
- RAG 文档加载与向量化
- 预约 CRUD

## 📋 智能体工具清单

智能体 `XiaozhiAgent` 共注册 **8 个业务工具**：

| 工具名 | 功能 | 数据源 |
|--------|------|--------|
| 查询排班表 | 按日期查询医生排班 | doctor_schedule |
| 查询号源 | 查询科室/医生号源剩余情况 | doctor_schedule + appointment |
| 预约挂号 | 校验后创建预约记录 | appointment |
| 取消预约挂号 | 按条件删除预约 | appointment |
| 签到取号 | 到院签到，分配排队号 | queue_record |
| 查询排队进度 | 查看科室叫号进度 | queue_record |
| 查询我的排队号 | 查看自己的排队位置 | queue_record |
| 过号重排 | 过号后重新取号 | queue_record |

## 🗺️ 就诊流程

```
分诊推荐科室 → 查询排班/号源 → 预约挂号 → 到院签到取号 → 候诊排队 → 叫号就诊
   (AI)           (工具)         (工具)      (工具)        (工具)      (人工)
```

## 📝 License

MIT License

---

**硅谷小智** — 从挂号到就诊，全程 AI 伴诊 🩺
