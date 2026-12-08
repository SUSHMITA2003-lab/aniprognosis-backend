package com.aniprognosis.store;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;
public interface PetOrderRepository extends JpaRepository<PetOrder,String>{List<PetOrder> findAllByOwnerEmailOrderByCreatedAtDesc(String email);List<PetOrder> findAllByStoreOwnerEmailOrderByCreatedAtDesc(String email);Optional<PetOrder> findByIdAndStoreOwnerEmail(String id,String email);Optional<PetOrder> findByIdAndOwnerEmail(String id,String email);}
