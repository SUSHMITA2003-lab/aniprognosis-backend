package com.aniprognosis.knowledge;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface KnowledgeChunkRepository extends JpaRepository<KnowledgeChunk,String>{List<KnowledgeChunk> findAllByDocumentPublishedTrue();}
