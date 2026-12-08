package com.aniprognosis.admin;

import com.aniprognosis.common.ApiException;
import com.aniprognosis.knowledge.*;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController @RequestMapping("/api/admin/knowledge") @PreAuthorize("hasAnyRole('ADMIN','VET')")
public class KnowledgeAdminController {
    private final KnowledgeService service;private final KnowledgeDocumentRepository docs;
    public KnowledgeAdminController(KnowledgeService service,KnowledgeDocumentRepository docs){this.service=service;this.docs=docs;}
    @PostMapping(consumes="multipart/form-data") @PreAuthorize("hasRole('ADMIN')")
    public KnowledgeView upload(@RequestParam MultipartFile file,@RequestParam @NotBlank String title,@RequestParam(defaultValue="all") String species,@RequestParam @NotBlank String sourceName,@RequestParam(required=false) String sourceUrl,Authentication auth){return view(service.ingest(file,title,species,sourceName,sourceUrl,auth.getName()));}
    @GetMapping public List<KnowledgeView> list(){return docs.findAllByOrderByCreatedAtDesc().stream().map(this::view).toList();}
    @PatchMapping("/{id}/publish") public KnowledgeView publish(@PathVariable String id,@RequestParam boolean value){KnowledgeDocument d=docs.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Knowledge source not found."));d.setPublished(value);return view(docs.save(d));}
    private KnowledgeView view(KnowledgeDocument d){return new KnowledgeView(d.getId(),d.getTitle(),d.getSpecies(),d.getSourceName(),d.getSourceUrl(),d.isPublished());}
    public record KnowledgeView(String id,String title,String species,String sourceName,String sourceUrl,boolean published){}
}
