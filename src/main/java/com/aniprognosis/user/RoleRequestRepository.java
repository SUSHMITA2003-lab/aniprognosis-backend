package com.aniprognosis.user;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;
public interface RoleRequestRepository extends JpaRepository<RoleRequest,String>{List<RoleRequest> findAllByStatusOrderByCreatedAtAsc(RequestStatus status);boolean existsByUserEmailAndRequestedRoleAndStatus(String email,com.aniprognosis.security.Role role,RequestStatus status);}
