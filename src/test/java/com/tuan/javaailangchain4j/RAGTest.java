package com.tuan.javaailangchain4j;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.IngestionResult;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class RAGTest {

    @Test
    public void testReadDocument(){
        //文档加载器，也就是会把文档里面的内容读取出来
        Document document = FileSystemDocumentLoader.loadDocument("E:实验.md");
        System.out.println(document.text());

    }
    /**
     * 解析PDF
     */
    @Test
    public void testReadPdf(){
        //从你的电脑本地磁盘中读取一个 PDF 文件，并将其解析提取为 AI 可以理解的纯文本文档对象。
        Document document = FileSystemDocumentLoader.loadDocument("E:/阅读文献/IOTJ.pdf",new ApachePdfBoxDocumentParser());
        System.out.println(document);
    }
    /**
     * 加载文档并存入向量数据库
     */
    @Test
    public void testIngestor(){
        //文档加载器，也就是会把文档里面的内容读取出来
        Document document = FileSystemDocumentLoader.loadDocument("E:实验.md");
        //创建一个向量数据库
        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
        //将原始文本和向量存储到向量数据库中
        //1、文档分割
        //2、文件向量化
        //3、存储到向量数据库中
         EmbeddingStoreIngestor.ingest(document, embeddingStore);
        //查看向量数据库内容
        System.out.println(embeddingStore);

    }

}
