package com.aniprognosis.knowledge;

import java.io.IOException;
import java.util.*;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.aniprognosis.common.ApiException;

@Service
public class KnowledgeService {
    private static final int CHUNK=1200, OVERLAP=180;
    private final KnowledgeDocumentRepository docs; private final KnowledgeChunkRepository chunks; private final EmbeddingModel embeddings;
    public KnowledgeService(KnowledgeDocumentRepository docs,KnowledgeChunkRepository chunks,EmbeddingModel embeddings){this.docs=docs;this.chunks=chunks;this.embeddings=embeddings;}
    @Transactional public KnowledgeDocument ingest(MultipartFile file,String title,String species,String sourceName,String sourceUrl,String uploader){
        if(file.isEmpty()||file.getOriginalFilename()==null||!file.getOriginalFilename().toLowerCase().endsWith(".pdf")) throw new ApiException(HttpStatus.BAD_REQUEST,"Upload a non-empty PDF file.");
        try(var pdf=Loader.loadPDF(file.getBytes())){
            KnowledgeDocument doc=docs.save(new KnowledgeDocument(title,species.toLowerCase(),sourceName,sourceUrl,uploader));
            long chunksBefore=chunks.count();
            PDFTextStripper stripper=new PDFTextStripper();
            for(int page=1;page<=pdf.getNumberOfPages();page++){
                stripper.setStartPage(page);stripper.setEndPage(page);String pageText=stripper.getText(pdf).replaceAll("\\s+"," ").trim();
                List<String> sections=split(pageText);int n=1;
                for(String section:sections){String vector=encode(embeddings.embed(section));chunks.save(new KnowledgeChunk(doc,page,n++,section,vector));}
            }
            if(chunks.count()==chunksBefore) throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,"No readable text found. Scanned PDFs need OCR before ingestion.");
            return doc;
        }catch(IOException e){throw new ApiException(HttpStatus.BAD_REQUEST,"Could not read the PDF.");}
    }
    public List<KnowledgeChunk> retrieve(String query,String species,int limit){
        float[] q=embeddings.embed(query);List<KnowledgeChunk> eligible=chunks.findAllByDocumentPublishedTrue();
        return eligible.stream().filter(c->species==null||species.isBlank()||c.getDocument().getSpecies().equalsIgnoreCase("all")||c.getDocument().getSpecies().equalsIgnoreCase(species))
                .map(c->Map.entry(c,similarity(q,vector(c.getEmbeddingJson())))).filter(e->e.getValue()>0.05)
                .sorted(Map.Entry.<KnowledgeChunk,Double>comparingByValue().reversed()).limit(limit).map(Map.Entry::getKey).toList();
    }
    private String encode(float[] vector){StringJoiner values=new StringJoiner(",");for(float value:vector)values.add(Float.toString(value));return values.toString();}
    private float[] vector(String stored){if(stored==null||stored.isBlank())return new float[0];try{String[] values=stored.split(",");float[] vector=new float[values.length];for(int i=0;i<values.length;i++)vector[i]=Float.parseFloat(values[i]);return vector;}catch(NumberFormatException e){return new float[0];}}
    private double similarity(float[] a,float[] b){if(a.length==0||a.length!=b.length)return 0;double dot=0,aa=0,bb=0;for(int i=0;i<a.length;i++){dot+=a[i]*b[i];aa+=a[i]*a[i];bb+=b[i]*b[i];}return aa==0||bb==0?0:dot/(Math.sqrt(aa)*Math.sqrt(bb));}
    private List<String> split(String text){List<String> out=new ArrayList<>();if(text.isBlank())return out;for(int start=0;start<text.length();){int end=Math.min(start+CHUNK,text.length());if(end<text.length()){int space=text.lastIndexOf(' ',end);if(space>start+CHUNK/2)end=space;}String s=text.substring(start,end).trim();if(!s.isBlank())out.add(s);if(end>=text.length())break;start=Math.max(start+1,end-OVERLAP);}return out;}
}
