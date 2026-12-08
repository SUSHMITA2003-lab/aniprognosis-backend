package com.aniprognosis.user;

import com.aniprognosis.common.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/profile")
public class ProfileController {
    private final AppUserRepository users; public ProfileController(AppUserRepository users){this.users=users;}
    @GetMapping("/me") public Profile me(Authentication a){return view(find(a));}
    @PutMapping("/me") public Profile update(Authentication a,@Valid @RequestBody UpdateProfile r){AppUser u=find(a);u.setName(r.name().trim());u.setPhone(r.phone());return view(users.save(u));}
    private AppUser find(Authentication a){return users.findByEmailIgnoreCase(a.getName()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Profile not found."));}
    private Profile view(AppUser u){return new Profile(u.getId(),u.getName(),u.getEmail(),u.getPhone(),u.getRole().name());}
    public record UpdateProfile(@jakarta.validation.constraints.NotBlank @Size(max=100) String name,@Size(max=30) String phone){}
    public record Profile(String id,String name,String email,String phone,String role){}
}
