package com.aniprognosis.knowledge;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="knowledge_documents")
public class KnowledgeDocument {
    @Id private String id=UUID.randomUUID().toString();
    @Column(nullable=false) private String title;
    @Column(nullable=false) private String species;
    @Column(nullable=false) private String sourceName;
    private String sourceUrl;
    @Column(nullable=false) private String uploadedBy;
    @Column(nullable=false) private boolean published=false;
    @Column(nullable=false) private Instant createdAt=Instant.now();
    protected KnowledgeDocument(){}
    public KnowledgeDocument(String title,String species,String sourceName,String sourceUrl,String uploadedBy){this.title=title;this.species=species;this.sourceName=sourceName;this.sourceUrl=sourceUrl;this.uploadedBy=uploadedBy;}
    public String getId(){return id;} public String getTitle(){return title;} public String getSpecies(){return species;} public String getSourceName(){return sourceName;} public String getSourceUrl(){return sourceUrl;} public String getUploadedBy(){return uploadedBy;} public boolean isPublished(){return published;} public void setPublished(boolean v){published=v;}
}
