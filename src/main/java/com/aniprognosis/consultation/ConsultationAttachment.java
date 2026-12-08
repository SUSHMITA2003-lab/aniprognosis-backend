package com.aniprognosis.consultation;
import jakarta.persistence.*;import java.time.Instant;import java.util.UUID;
@Entity @Table(name="consultation_attachments")
public class ConsultationAttachment {
    @Id private String id=UUID.randomUUID().toString();@ManyToOne(optional=false,fetch=FetchType.LAZY) private Consultation consultation;@Column(nullable=false) private String storedName;@Column(nullable=false) private String originalName;@Column(nullable=false) private String contentType;@Column(nullable=false) private long sizeBytes;@Column(nullable=false) private Instant uploadedAt=Instant.now();protected ConsultationAttachment(){}public ConsultationAttachment(Consultation c,String stored,String original,String type,long size){consultation=c;storedName=stored;originalName=original;contentType=type;sizeBytes=size;}public String getId(){return id;}public Consultation getConsultation(){return consultation;}public String getStoredName(){return storedName;}public String getOriginalName(){return originalName;}public String getContentType(){return contentType;}public long getSizeBytes(){return sizeBytes;}public Instant getUploadedAt(){return uploadedAt;}
}
