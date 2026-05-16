package com.tuan.javaailangchain4j.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.tuan.javaailangchain4j.store.MongChatMemoryStore;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.mongodb.MongoDbEmbeddingStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
public class XiaozhiAgentConfig {

    @Value("${app.atlas.uri}")
    private String atlasUri;

    @Value("${app.atlas.database}")
    private String atlasDatabase;

    @Value("${app.rag.reingest:false}")
    private boolean reingest;

    @Autowired
    private MongChatMemoryStore mongChatMemoryStore;

    /**
     * 提供不同会话ID的会话内存
     */
    @Bean
    ChatMemoryProvider xiaozhiChatMemoryProvider(){
        return memoryId->MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(20)
                .chatMemoryStore(mongChatMemoryStore)
                .build();
    }

    /**
     * MongoDB Atlas 向量存储
     */
    @Bean
    MongoDbEmbeddingStore mongoDbEmbeddingStore(){
        MongoClient mongoClient = MongoClients.create(atlasUri);
        return new MongoDbEmbeddingStore(
                mongoClient,
                atlasDatabase,
                "knowledge_vectors",
                "vector_index",
                null,
                null,
                null,
                null,
                false
        );
    }

    /**
     * 文档向量化并入库（仅首次或文档变更时执行）
     */
    @Bean
    String ragIngestion(MongoDbEmbeddingStore embeddingStore, EmbeddingModel embeddingModel){
        if (!reingest) {
            return "skip";
        }
        Document document1 = FileSystemDocumentLoader.loadDocument("E:/konwledge/医院信息.md");
        Document documen2 = FileSystemDocumentLoader.loadDocument("E:/konwledge/科室信息.md");
        Document document3 = FileSystemDocumentLoader.loadDocument("E:/konwledge/神经内科.md");
        List<Document> documents = Arrays.asList(document1, documen2, document3);

        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();
        ingestor.ingest(documents);
        return "done";
    }

    /**
     * RAG 内容检索器
     */
    @Bean
    ContentRetriever contentRetrieverXiaozhi(MongoDbEmbeddingStore embeddingStore, EmbeddingModel embeddingModel){
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .build();
    }
}
