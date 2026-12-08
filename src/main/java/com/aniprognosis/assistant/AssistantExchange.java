package com.aniprognosis.assistant;

import com.aniprognosis.user.AppUser;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="assistant_exchanges")
public class AssistantExchange {
    @Id private String id=UUID.randomUUID().toString();
    @ManyToOne(optional=false,fetch=FetchType.LAZY) private AppUser owner;
    private String petId;
    @Column(nullable=false,length=2000) private String question;
    @Lob @Column(nullable=false,columnDefinition="LONGTEXT") private String answer;
    @Column(nullable=false) private Instant createdAt=Instant.now();
    protected AssistantExchange(){}
    public AssistantExchange(AppUser owner,String petId,String question,String answer){this.owner=owner;this.petId=petId;this.question=question;this.answer=answer;}
}
