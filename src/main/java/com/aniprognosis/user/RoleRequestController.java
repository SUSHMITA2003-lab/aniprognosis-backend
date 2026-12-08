package com.aniprognosis.user;
import com.aniprognosis.security.Role;import jakarta.validation.Valid;import jakarta.validation.constraints.*;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/roles")
public class RoleRequestController {
    private final RoleRequestRepository requests;public RoleRequestController(RoleRequestRepository requests){this.requests=requests;}
    @PostMapping("/request") public RoleRequest request(Authentication auth,@Valid @RequestBody RequestRole r){if(r.role()==Role.ADMIN||r.role()==Role.PET_OWNER)throw new IllegalArgumentException("You can request VET, STORE, or SELLER access only.");if(requests.existsByUserEmailAndRequestedRoleAndStatus(auth.getName(),r.role(),RequestStatus.PENDING))throw new IllegalArgumentException("A matching role request is already pending.");return requests.save(new RoleRequest(auth.getName(),r.role(),r.note()));}
    public record RequestRole(@NotNull Role role,@Size(max=1000) String note){}
}
