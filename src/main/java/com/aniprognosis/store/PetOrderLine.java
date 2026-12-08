package com.aniprognosis.store;

import jakarta.persistence.*;import java.math.BigDecimal;import java.util.UUID;
@Entity @Table(name="pet_order_lines")
public class PetOrderLine {
    @Id private String id=UUID.randomUUID().toString();@ManyToOne(optional=false,fetch=FetchType.LAZY) private PetOrder order;@ManyToOne(optional=false,fetch=FetchType.LAZY) private Medicine medicine;private int quantity;@Column(nullable=false,precision=10,scale=2) private BigDecimal unitPrice;
    protected PetOrderLine(){}PetOrderLine(PetOrder order,Medicine medicine,int quantity){this.order=order;this.medicine=medicine;this.quantity=quantity;this.unitPrice=medicine.getPrice();}
    public String getMedicineName(){return medicine.getName();}public Medicine getMedicine(){return medicine;}public int getQuantity(){return quantity;}public BigDecimal getUnitPrice(){return unitPrice;}
}
