package com.aniprognosis.store;

import jakarta.persistence.*;import java.time.Instant;import java.util.*;
@Entity @Table(name="pet_orders")
public class PetOrder {
    @Id private String id=UUID.randomUUID().toString();
    @Column(nullable=false) private String ownerEmail;
    @Column(nullable=false,length=500) private String deliveryAddress;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) private PetStore store;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private OrderStatus status=OrderStatus.PLACED;
    @Column(nullable=false) private Instant createdAt=Instant.now();
    @OneToMany(mappedBy="order",cascade=CascadeType.ALL,orphanRemoval=true) private List<PetOrderLine> lines=new ArrayList<>();
    protected PetOrder(){}
    public PetOrder(String owner,PetStore store,String deliveryAddress){ownerEmail=owner;this.store=store;this.deliveryAddress=deliveryAddress;}
    public void addLine(Medicine medicine,int quantity){lines.add(new PetOrderLine(this,medicine,quantity));}
    public String getId(){return id;}public String getOwnerEmail(){return ownerEmail;}public String getDeliveryAddress(){return deliveryAddress;}public PetStore getStore(){return store;}public OrderStatus getStatus(){return status;}public Instant getCreatedAt(){return createdAt;}public List<PetOrderLine> getLines(){return lines;}public void setStatus(OrderStatus s){status=s;}
}
