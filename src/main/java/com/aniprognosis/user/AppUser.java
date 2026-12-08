package com.aniprognosis.user;

import com.aniprognosis.security.Role;
import jakarta.persistence.*;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Entity @Table(name="app_users", uniqueConstraints=@UniqueConstraint(columnNames="email"))
public class AppUser implements UserDetails {
    @Id private String id = UUID.randomUUID().toString();
    @Column(nullable=false) private String name;
    @Column(nullable=false, unique=true) private String email;
    @Column(nullable=false) private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Role role = Role.PET_OWNER;
    private String phone;
    private boolean enabled = true;
    protected AppUser() {}
    public AppUser(String name, String email, String passwordHash, Role role) { this.name=name; this.email=email.toLowerCase(); this.passwordHash=passwordHash; this.role=role; }
    public String getId(){return id;} public String getName(){return name;} public String getEmail(){return email;} public Role getRole(){return role;} public String getPhone(){return phone;}
    public void setName(String v){name=v;} public void setPhone(String v){phone=v;} public void setRole(Role role){this.role=role;}
    @Override public Collection<? extends GrantedAuthority> getAuthorities(){return List.of(new SimpleGrantedAuthority("ROLE_"+role.name()));}
    @Override public String getPassword(){return passwordHash;} @Override public String getUsername(){return email;}
    @Override public boolean isAccountNonExpired(){return true;} @Override public boolean isAccountNonLocked(){return true;} @Override public boolean isCredentialsNonExpired(){return true;} @Override public boolean isEnabled(){return enabled;}
}
