package com.aniprognosis.store;

import jakarta.persistence.*;
import java.util.UUID;
@Entity @Table(name="pet_stores")
public class PetStore {
    @Id private String id=UUID.randomUUID().toString();
    @Column(nullable=false) private String ownerEmail;
    @Column(nullable=false) private String name;
    @Column(nullable=false) private String address;
    private String phone;
    private boolean approved=false;
    protected PetStore(){}
    public PetStore(String owner,String name,String address,String phone){ownerEmail=owner;this.name=name;this.address=address;this.phone=phone;}
    public String getId(){return id;}public String getOwnerEmail(){return ownerEmail;}public String getName(){return name;}public String getAddress(){return address;}public String getPhone(){return phone;}public boolean isApproved(){return approved;}public void setApproved(boolean v){approved=v;}
}
