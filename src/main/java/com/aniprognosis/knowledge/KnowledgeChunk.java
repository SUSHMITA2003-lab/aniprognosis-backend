package com.aniprognosis.knowledge;

import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name="knowledge_chunks",indexes={@Index(name="idx_knowledge_doc",columnList="document_id")})
public class KnowledgeChunk {
    @Id private String id=UUID.randomUUID().toString();
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="document_id",nullable=false) private KnowledgeDocument document;
    @Column(nullable=false) private int pageNumber;
    @Column(nullable=false) private int chunkNumber;
    @Lob @Column(nullable=false,columnDefinition="LONGTEXT") private String content;
    @Lob @Column(columnDefinition="LONGTEXT") private String embeddingJson;
    protected KnowledgeChunk(){}
    public KnowledgeChunk(KnowledgeDocument document,int pageNumber,int chunkNumber,String content,String embeddingJson){this.document=document;this.pageNumber=pageNumber;this.chunkNumber=chunkNumber;this.content=content;this.embeddingJson=embeddingJson;}
    public String getId(){return id;} public KnowledgeDocument getDocument(){return document;} public int getPageNumber(){return pageNumber;} public int getChunkNumber(){return chunkNumber;} public String getContent(){return content;} public String getEmbeddingJson(){return embeddingJson;}
}
