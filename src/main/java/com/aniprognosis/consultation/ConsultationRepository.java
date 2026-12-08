package com.aniprognosis.consultation;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ConsultationRepository extends JpaRepository<Consultation,String>{List<Consultation> findAllByOwnerEmailOrderByCreatedAtDesc(String email);List<Consultation> findAllByVetEmailOrderByRequestedAtAsc(String email);List<Consultation> findAllByVetEmailIsNullAndStatusOrderByRequestedAtAsc(ConsultationStatus status);Optional<Consultation> findByIdAndOwnerEmail(String id,String email);Optional<Consultation> findByIdAndVetEmail(String id,String email);}
