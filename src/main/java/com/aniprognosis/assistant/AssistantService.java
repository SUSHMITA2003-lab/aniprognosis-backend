package com.aniprognosis.assistant;

import com.aniprognosis.common.ApiException;
import com.aniprognosis.knowledge.*;
import com.aniprognosis.pet.*;
import com.aniprognosis.user.*;
import java.util.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssistantService {
    private static final String DISCLAIMER="Educational information only. This is not a veterinary diagnosis or treatment plan. Contact a licensed veterinarian for advice; seek urgent care for breathing difficulty, collapse, seizures, severe bleeding, suspected poisoning, or rapidly worsening symptoms.";
    private final ChatClient chat;private final KnowledgeService knowledge;private final PetRepository pets;private final AppUserRepository users;private final AssistantExchangeRepository exchanges;
    public AssistantService(ChatClient.Builder builder,KnowledgeService knowledge,PetRepository pets,AppUserRepository users,AssistantExchangeRepository exchanges){this.chat=builder.build();this.knowledge=knowledge;this.pets=pets;this.users=users;this.exchanges=exchanges;}
    @Transactional public Answer ask(String email,Question q){
        String species=null;
        if(q.petId()!=null&&!q.petId().isBlank())species=pets.findByIdAndOwnerEmail(q.petId(),email).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Pet not found.")).getSpecies();
        List<KnowledgeChunk> context=knowledge.retrieve(q.question(),species,5);
        if(context.isEmpty()){
            String fallback="I couldn't find relevant vet-reviewed information in the available knowledge sources. Please contact a veterinarian for advice. If your pet has trouble breathing, collapses, has a seizure, is bleeding heavily, may have been poisoned, or is getting worse quickly, seek emergency veterinary care now.";
            save(email,q,fallback);return new Answer(fallback+"\n\n"+DISCLAIMER,List.of(),true);
        }
        String material=context.stream().map(c->"SOURCE: "+c.getDocument().getSourceName()+" | "+c.getDocument().getTitle()+" | page "+c.getPageNumber()+"\n"+c.getContent()).reduce((a,b)->a+"\n\n---\n\n"+b).orElse("");
        String response=chat.prompt().system("You are an educational pet-care assistant. You are not a veterinarian. Use only the supplied vetted source excerpts for factual health claims. Never diagnose, prescribe medication, or invent a source. If evidence is insufficient, say so and recommend a veterinarian. Be concise and prioritize urgent symptoms. Cite each supported claim as [Source: title, p. N].")
                .user("Species: "+(species==null?"not specified":species)+"\nQuestion: "+q.question()+"\n\nVET-REVIEWED SOURCE EXCERPTS:\n"+material).call().content();
        if(response==null||response.isBlank())response="I could not prepare a grounded answer. Please contact a veterinarian.";
        save(email,q,response);
        List<Source> sources=context.stream().map(c->new Source(c.getDocument().getTitle(),c.getDocument().getSourceName(),c.getPageNumber(),c.getDocument().getSourceUrl())).distinct().toList();
        return new Answer(response+"\n\n"+DISCLAIMER,sources,false);
    }
    private void save(String email,Question q,String a){exchanges.save(new AssistantExchange(users.findByEmailIgnoreCase(email).orElseThrow(),q.petId(),q.question(),a));}
    public record Question(@jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max=2000) String question,String petId){}
    public record Source(String title,String sourceName,int page,String url){}
    public record Answer(String answer,List<Source> sources,boolean noRelevantSources){}
}
