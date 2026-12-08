package com.aniprognosis.consultation;

import com.aniprognosis.common.ApiException;
import com.aniprognosis.pet.PetRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/consultations")
public class ConsultationController {
    private final ConsultationRepository repository;private final PetRepository pets;
    public ConsultationController(ConsultationRepository repository,PetRepository pets){this.repository=repository;this.pets=pets;}
    @PostMapping public View request(Authentication auth,@Valid @RequestBody Request r){if(!pets.findByIdAndOwnerEmail(r.petId(),auth.getName()).isPresent())throw new ApiException(HttpStatus.NOT_FOUND,"Pet not found.");if(r.requestedAt().isBefore(LocalDateTime.now()))throw new ApiException(HttpStatus.BAD_REQUEST,"Choose a future consultation time.");return view(repository.save(new Consultation(auth.getName(),r.petId(),r.requestedAt(),r.concern())));}
    @GetMapping("/mine") public List<View> mine(Authentication a){return repository.findAllByOwnerEmailOrderByCreatedAtDesc(a.getName()).stream().map(this::view).toList();}
    @GetMapping("/vet") @PreAuthorize("hasRole('VET')") public List<View> vetQueue(Authentication a){return repository.findAllByVetEmailOrderByRequestedAtAsc(a.getName()).stream().map(this::view).toList();}
    @GetMapping("/vet/available") @PreAuthorize("hasRole('VET')") public List<View> available(){return repository.findAllByVetEmailIsNullAndStatusOrderByRequestedAtAsc(ConsultationStatus.REQUESTED).stream().map(this::view).toList();}
    @PatchMapping("/{id}/assign") @PreAuthorize("hasRole('VET')") public View assign(Authentication a,@PathVariable String id){Consultation c=repository.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Consultation not found."));if(c.getVetEmail()!=null&&!c.getVetEmail().equals(a.getName()))throw new ApiException(HttpStatus.FORBIDDEN,"This consultation is assigned to another vet.");c.assign(a.getName());return view(repository.save(c));}
    @PatchMapping("/{id}/status") @PreAuthorize("hasAnyRole('VET','ADMIN')") public View status(Authentication a,@PathVariable String id,@RequestParam ConsultationStatus value){Consultation c=repository.findByIdAndVetEmail(id,a.getName()).orElseGet(()->{if(a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN")))return repository.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Consultation not found."));throw new ApiException(HttpStatus.NOT_FOUND,"Consultation not found.");});c.setStatus(value);return view(repository.save(c));}
    @PatchMapping("/{id}/cancel") public View cancel(Authentication a,@PathVariable String id){Consultation c=repository.findByIdAndOwnerEmail(id,a.getName()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Consultation not found."));if(c.getStatus()==ConsultationStatus.COMPLETED)throw new ApiException(HttpStatus.CONFLICT,"Completed consultation cannot be cancelled.");c.setStatus(ConsultationStatus.CANCELLED);return view(repository.save(c));}
    private View view(Consultation c){return new View(c.getId(),c.getOwnerEmail(),c.getPetId(),c.getVetEmail(),c.getRequestedAt(),c.getConcern(),c.getStatus().name());}
    public record Request(@NotBlank String petId,@NotNull @Future LocalDateTime requestedAt,@NotBlank @Size(max=2000) String concern){}
    public record View(String id,String ownerEmail,String petId,String vetEmail,LocalDateTime requestedAt,String concern,String status){}
}
