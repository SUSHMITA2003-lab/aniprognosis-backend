package com.aniprognosis.auth;

import com.aniprognosis.common.ApiException;
import com.aniprognosis.security.JwtService;
import com.aniprognosis.security.Role;
import com.aniprognosis.user.AppUser;
import com.aniprognosis.user.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final AppUserRepository users; private final PasswordEncoder encoder; private final AuthenticationManager auth; private final JwtService jwt;
    public AuthService(AppUserRepository users,PasswordEncoder encoder,AuthenticationManager auth,JwtService jwt){this.users=users;this.encoder=encoder;this.auth=auth;this.jwt=jwt;}
    @Transactional public AuthResponse register(RegisterRequest r){
        if(users.existsByEmailIgnoreCase(r.email())) throw new ApiException(HttpStatus.CONFLICT,"An account with this email already exists.");
        AppUser u=users.save(new AppUser(r.name().trim(),r.email().trim(),encoder.encode(r.password()), Role.PET_OWNER));
        return response(u);
    }
    public AuthResponse login(LoginRequest r){
        auth.authenticate(new UsernamePasswordAuthenticationToken(r.email().trim().toLowerCase(),r.password()));
        return response(users.findByEmailIgnoreCase(r.email()).orElseThrow());
    }
    private AuthResponse response(AppUser u){return new AuthResponse(jwt.create(u),new UserView(u.getId(),u.getName(),u.getEmail(),u.getRole().name()));}
    public record RegisterRequest(@jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max=100) String name,@jakarta.validation.constraints.Email @jakarta.validation.constraints.NotBlank String email,@jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(min=10,max=72) String password){}
    public record LoginRequest(@jakarta.validation.constraints.Email @jakarta.validation.constraints.NotBlank String email,@jakarta.validation.constraints.NotBlank String password){}
    public record UserView(String id,String name,String email,String role){}
    public record AuthResponse(String token,UserView user){}
}
