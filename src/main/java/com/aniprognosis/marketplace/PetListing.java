package com.aniprognosis.marketplace;

import jakarta.persistence.*;import java.math.BigDecimal;import java.time.Instant;import java.util.UUID;
@Entity @Table(name="pet_listings")
public class PetListing {
    @Id private String id=UUID.randomUUID().toString();@Column(nullable=false) private String sellerEmail;@Enumerated(EnumType.STRING) @Column(nullable=false) private ListingType type;@Column(nullable=false) private String petName;@Column(nullable=false) private String species;private String breed;private Integer ageMonths;@Column(length=2000) private String description;private BigDecimal price;@Column(nullable=false) private String location;@Enumerated(EnumType.STRING) @Column(nullable=false) private ListingStatus status=ListingStatus.PENDING;@Column(nullable=false) private Instant createdAt=Instant.now();
    protected PetListing(){}public PetListing(String owner,ListingType type,String petName,String species,String breed,Integer ageMonths,String description,BigDecimal price,String location){sellerEmail=owner;this.type=type;this.petName=petName;this.species=species;this.breed=breed;this.ageMonths=ageMonths;this.description=description;this.price=price;this.location=location;}
    public String getId(){return id;}public String getSellerEmail(){return sellerEmail;}public ListingType getType(){return type;}public String getPetName(){return petName;}public String getSpecies(){return species;}public String getBreed(){return breed;}public Integer getAgeMonths(){return ageMonths;}public String getDescription(){return description;}public BigDecimal getPrice(){return price;}public String getLocation(){return location;}public ListingStatus getStatus(){return status;}public Instant getCreatedAt(){return createdAt;}public void setStatus(ListingStatus s){status=s;}
}
