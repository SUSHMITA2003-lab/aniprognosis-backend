package com.aniprognosis.store;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;
public interface PetStoreRepository extends JpaRepository<PetStore,String>{List<PetStore> findAllByApprovedTrueOrderByName();Optional<PetStore> findByIdAndOwnerEmail(String id,String owner);}
