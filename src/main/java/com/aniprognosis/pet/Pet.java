package com.aniprognosis.pet;

import com.aniprognosis.user.AppUser;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity @Table(name="pets")
public class Pet {
    @Id private String id=UUID.randomUUID().toString();
    @ManyToOne(optional=false,fetch=FetchType.LAZY) private AppUser owner;
    @Column(nullable=false) private String name;
    @Column(nullable=false) private String species;
    private String breed;
    private LocalDate dateOfBirth;
    private String sex;
    @Column(length=1000) private String notes;
    protected Pet(){}
    public Pet(AppUser owner,String name,String species,String breed,LocalDate dateOfBirth,String sex,String notes){this.owner=owner;this.name=name;this.species=species;this.breed=breed;this.dateOfBirth=dateOfBirth;this.sex=sex;this.notes=notes;}
    public String getId(){return id;} public AppUser getOwner(){return owner;} public String getName(){return name;} public String getSpecies(){return species;} public String getBreed(){return breed;} public LocalDate getDateOfBirth(){return dateOfBirth;} public String getSex(){return sex;} public String getNotes(){return notes;}
    public void update(String n,String sp,String b,LocalDate dob,String sx,String nt){name=n;species=sp;breed=b;dateOfBirth=dob;sex=sx;notes=nt;}
}
