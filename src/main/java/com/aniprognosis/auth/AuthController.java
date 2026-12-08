package com.aniprognosis.auth;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service; public AuthController(AuthService service){this.service=service;}
    @PostMapping("/register") public AuthService.AuthResponse register(@Valid @RequestBody AuthService.RegisterRequest r){return service.register(r);}
    @PostMapping("/login") public AuthService.AuthResponse login(@Valid @RequestBody AuthService.LoginRequest r){return service.login(r);}
}
