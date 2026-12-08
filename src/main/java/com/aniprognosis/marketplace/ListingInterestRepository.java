package com.aniprognosis.marketplace;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;
public interface ListingInterestRepository extends JpaRepository<ListingInterest,String>{boolean existsByListingIdAndInterestedEmail(String listingId,String email);List<ListingInterest> findAllByListingSellerEmailOrderByCreatedAtDesc(String email);}
