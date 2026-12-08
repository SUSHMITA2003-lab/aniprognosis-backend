package com.aniprognosis.config;

import com.aniprognosis.security.Role;
import com.aniprognosis.user.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminBootstrap implements ApplicationRunner {
    private final AppUserRepository users;private final PasswordEncoder passwords;
    @Value("${BOOTSTRAP_ADMIN_EMAIL:}") private String email;
    @Value("${BOOTSTRAP_ADMIN_PASSWORD:}") private String password;
    @Value("${BOOTSTRAP_ADMIN_NAME:AniPrognosis Admin}") private String name;
    public AdminBootstrap(AppUserRepository users,PasswordEncoder passwords){this.users=users;this.passwords=passwords;}
    @Override @Transactional public void run(ApplicationArguments args){
        if(email.isBlank()&&password.isBlank())return;
        if(email.isBlank()||password.length()<16)throw new IllegalStateException("Set both BOOTSTRAP_ADMIN_EMAIL and a BOOTSTRAP_ADMIN_PASSWORD with at least 16 characters, or leave both empty.");
        if(users.existsByEmailIgnoreCase(email))return;
        users.save(new AppUser(name,email,passwords.encode(password),Role.ADMIN));
    }
}
