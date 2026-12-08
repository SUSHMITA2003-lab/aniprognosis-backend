package com.aniprognosis.consultation;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;
public interface ConsultationAttachmentRepository extends JpaRepository<ConsultationAttachment,String>{List<ConsultationAttachment> findAllByConsultationIdOrderByUploadedAtAsc(String consultationId);Optional<ConsultationAttachment> findByIdAndConsultationId(String id,String consultationId);}
