package io.github.sever0x.listingservice.repository.specification;

import io.github.sever0x.listingservice.domain.Listing;
import io.github.sever0x.listingservice.domain.ListingStatus;
import io.github.sever0x.listingservice.filter.ListingFilter;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * Specifications for filtering Listing entities based on various criteria.
 */
public class ListingSpecifications {

	/**
	 * Builds a Specification for Listing based on the provided ListingFilter.
	 *
	 * @param filter the filter criteria
	 * @return a Specification for Listing
	 */
	public static Specification<Listing> build(ListingFilter filter) {
		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();

			predicates.add(cb.equal(root.get("status"), ListingStatus.ACTIVE));

			if (filter.getListingTypes() != null && !filter.getListingTypes().isEmpty()) {
				predicates.add(root.get("type").in(filter.getListingTypes()));
			}

			if (filter.getBasePriceMin() != null) {
				predicates.add(cb.greaterThanOrEqualTo(root.get("basePrice"), filter.getBasePriceMin()));
			}
			if (filter.getBasePriceMax() != null) {
				predicates.add(cb.lessThanOrEqualTo(root.get("basePrice"), filter.getBasePriceMax()));
			}

			if (filter.getLivingSpaceMin() != null) {
				predicates.add(cb.greaterThanOrEqualTo(root.get("livingSpace"), filter.getLivingSpaceMin()));
			}
			if (filter.getLivingSpaceMax() != null) {
				predicates.add(cb.lessThanOrEqualTo(root.get("livingSpace"), filter.getLivingSpaceMax()));
			}

			if (filter.getHostId() != null) {
				predicates.add(cb.equal(root.get("hostId"), filter.getHostId()));
			}

			return cb.and(predicates.toArray(new Predicate[0]));
		};
	}
}
