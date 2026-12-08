package com.aniprognosis.knowledge;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocument,String>{List<KnowledgeDocument> findAllByOrderByCreatedAtDesc();}
