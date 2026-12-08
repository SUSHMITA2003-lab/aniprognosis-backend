package com.aniprognosis.store;

import jakarta.persistence.*;import java.math.BigDecimal;import java.util.UUID;
@Entity @Table(name="medicines")
public class Medicine {
    @Id private String id=UUID.randomUUID().toString();
    @ManyToOne(optional=false,fetch=FetchType.LAZY) private PetStore store;
    @Column(nullable=false) private String name;
    @Column(length=1000) private String description;
    @Column(nullable=false,precision=10,scale=2) private BigDecimal price;
    @Column(nullable=false) private int stock;
    @Version private long version;
    private boolean active=true;
    protected Medicine(){}
    public Medicine(PetStore store,String name,String description,BigDecimal price,int stock){this.store=store;this.name=name;this.description=description;this.price=price;this.stock=stock;}
    public String getId(){return id;}public PetStore getStore(){return store;}public String getName(){return name;}public String getDescription(){return description;}public BigDecimal getPrice(){return price;}public int getStock(){return stock;}public boolean isActive(){return active;}public void update(String n,String d,BigDecimal p,int s){name=n;description=d;price=p;stock=s;}public void remove(){active=false;}public void reduceStock(int q){if(q>stock)throw new IllegalArgumentException("Insufficient stock.");stock-=q;}public void restoreStock(int q){stock+=q;}
}
