package io.github.sever0x.listingservice.repository;

import io.github.sever0x.listingservice.domain.Listing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ListingRepository extends JpaRepository<Listing, Long>, JpaSpecificationExecutor<Listing> {

	boolean existsByIdAndHostId(Long id, Long hostId);
}
