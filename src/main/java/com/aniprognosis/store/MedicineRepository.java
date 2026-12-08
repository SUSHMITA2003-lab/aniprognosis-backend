package com.aniprognosis.store;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;
public interface MedicineRepository extends JpaRepository<Medicine,String>{List<Medicine> findAllByActiveTrueOrderByName();List<Medicine> findAllByStoreOwnerEmailAndActiveTrue(String owner);Optional<Medicine> findByIdAndStoreOwnerEmail(String id,String owner);}
