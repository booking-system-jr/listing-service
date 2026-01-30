package io.github.sever0x.listingservice.repository;

import io.github.sever0x.listingservice.domain.Listing;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListingRepository extends JpaRepository<Listing, Long> {
}
