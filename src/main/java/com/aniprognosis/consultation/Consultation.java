package com.aniprognosis.consultation;

import jakarta.persistence.*;
import java.time.*;
import java.util.UUID;

@Entity @Table(name="consultations")
public class Consultation {
    @Id private String id=UUID.randomUUID().toString();
    @Column(nullable=false) private String ownerEmail;
    @Column(nullable=false) private String petId;
    private String vetEmail;
    @Column(nullable=false) private LocalDateTime requestedAt;
    @Column(length=2000) private String concern;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private ConsultationStatus status=ConsultationStatus.REQUESTED;
    @Column(nullable=false) private Instant createdAt=Instant.now();
    protected Consultation(){}
    public Consultation(String owner,String pet,LocalDateTime at,String concern){ownerEmail=owner;petId=pet;requestedAt=at;this.concern=concern;}
    public String getId(){return id;} public String getOwnerEmail(){return ownerEmail;} public String getPetId(){return petId;} public String getVetEmail(){return vetEmail;} public LocalDateTime getRequestedAt(){return requestedAt;} public String getConcern(){return concern;} public ConsultationStatus getStatus(){return status;}
    public void assign(String vet){vetEmail=vet;status=ConsultationStatus.CONFIRMED;} public void setStatus(ConsultationStatus s){status=s;}
}
