package com.aniprognosis.pet;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PetRepository extends JpaRepository<Pet,String>{List<Pet> findAllByOwnerEmailOrderByName(String email);Optional<Pet> findByIdAndOwnerEmail(String id,String email);}
