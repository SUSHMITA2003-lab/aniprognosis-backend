package com.aniprognosis.pet;

import com.aniprognosis.common.ApiException;
import com.aniprognosis.user.AppUserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/pets")
public class PetController {
    private final PetRepository pets; private final AppUserRepository users;
    public PetController(PetRepository pets,AppUserRepository users){this.pets=pets;this.users=users;}
    @GetMapping public List<PetView> list(Authentication a){return pets.findAllByOwnerEmailOrderByName(a.getName()).stream().map(this::view).toList();}
    @PostMapping public PetView create(Authentication a,@Valid @RequestBody PetRequest r){var owner=users.findByEmailIgnoreCase(a.getName()).orElseThrow();return view(pets.save(new Pet(owner,r.name().trim(),r.species(),r.breed(),r.dateOfBirth(),r.sex(),r.notes())));}
    @GetMapping("/{id}") public PetView get(Authentication a,@PathVariable String id){return view(owned(a,id));}
    @PutMapping("/{id}") public PetView update(Authentication a,@PathVariable String id,@Valid @RequestBody PetRequest r){Pet p=owned(a,id);p.update(r.name().trim(),r.species(),r.breed(),r.dateOfBirth(),r.sex(),r.notes());return view(pets.save(p));}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(Authentication a,@PathVariable String id){pets.delete(owned(a,id));}
    private Pet owned(Authentication a,String id){return pets.findByIdAndOwnerEmail(id,a.getName()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Pet not found."));}
    private PetView view(Pet p){return new PetView(p.getId(),p.getName(),p.getSpecies(),p.getBreed(),p.getDateOfBirth(),p.getSex(),p.getNotes());}
    public record PetRequest(@NotBlank @Size(max=80) String name,@NotBlank @Size(max=40) String species,@Size(max=80) String breed,LocalDate dateOfBirth,@Size(max=20) String sex,@Size(max=1000) String notes){}
    public record PetView(String id,String name,String species,String breed,LocalDate dateOfBirth,String sex,String notes){}
}
