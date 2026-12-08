package com.aniprognosis.marketplace;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;
public interface PetListingRepository extends JpaRepository<PetListing,String>{List<PetListing> findAllByStatusOrderByCreatedAtDesc(ListingStatus status);List<PetListing> findAllBySellerEmailOrderByCreatedAtDesc(String owner);List<PetListing> findAllByStatusOrderByCreatedAtAsc(ListingStatus status);Optional<PetListing> findByIdAndSellerEmail(String id,String owner);}
