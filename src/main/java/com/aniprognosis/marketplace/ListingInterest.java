package com.aniprognosis.marketplace;
import jakarta.persistence.*;import java.time.Instant;import java.util.UUID;
@Entity @Table(name="listing_interests",uniqueConstraints=@UniqueConstraint(columnNames={"listing_id","interested_email"}))
public class ListingInterest {
    @Id private String id=UUID.randomUUID().toString();@ManyToOne(optional=false,fetch=FetchType.LAZY) private PetListing listing;@Column(nullable=false) private String interestedEmail;@Column(length=1000) private String message;@Column(nullable=false) private Instant createdAt=Instant.now();protected ListingInterest(){}public ListingInterest(PetListing listing,String email,String message){this.listing=listing;interestedEmail=email;this.message=message;}public String getId(){return id;}public String getInterestedEmail(){return interestedEmail;}public String getMessage(){return message;}public Instant getCreatedAt(){return createdAt;}
}
