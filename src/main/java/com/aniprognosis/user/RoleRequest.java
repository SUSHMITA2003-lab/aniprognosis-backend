package com.aniprognosis.user;
import com.aniprognosis.security.Role;import jakarta.persistence.*;import java.time.Instant;import java.util.UUID;
@Entity @Table(name="role_requests")
public class RoleRequest {
    @Id private String id=UUID.randomUUID().toString();@Column(nullable=false) private String userEmail;@Enumerated(EnumType.STRING) @Column(nullable=false) private Role requestedRole;@Column(length=1000) private String note;@Enumerated(EnumType.STRING) @Column(nullable=false) private RequestStatus status=RequestStatus.PENDING;@Column(nullable=false) private Instant createdAt=Instant.now();
    protected RoleRequest(){}public RoleRequest(String email,Role role,String note){userEmail=email;requestedRole=role;this.note=note;}public String getId(){return id;}public String getUserEmail(){return userEmail;}public Role getRequestedRole(){return requestedRole;}public String getNote(){return note;}public RequestStatus getStatus(){return status;}public Instant getCreatedAt(){return createdAt;}public void setStatus(RequestStatus s){status=s;}
}
