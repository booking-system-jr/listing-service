package io.github.sever0x.listingservice.service;

import io.github.sever0x.listingservice.dto.ListingCreateRequestDto;
import io.github.sever0x.listingservice.dto.ListingListResponseDto;
import io.github.sever0x.listingservice.dto.ListingResponseDto;
import io.github.sever0x.listingservice.dto.ListingUpdateRequestDto;
import io.github.sever0x.listingservice.filter.ListingFilter;

/**
 * Service interface for managing listings.
 */
public interface ListingService {

	/**
	 * Creates a new listing.
	 *
	 * @param listingCreateRequestDto the DTO containing listing creation data
	 * @param hostId
	 * @return the created listing response DTO
	 */
	ListingResponseDto createListing(ListingCreateRequestDto listingCreateRequestDto, Long hostId);

	/**
	 * Updates an existing listing.
	 *
	 * @param id                      the ID of the listing to update
	 * @param listingUpdateRequestDto the DTO containing updated listing data
	 * @param hostId
	 * @return the updated listing response DTO
	 */
	ListingResponseDto updateListing(Long id, ListingUpdateRequestDto listingUpdateRequestDto, Long hostId);

	/**
	 * Deletes a listing by its ID.
	 *
	 * @param id              the ID of the listing to delete
	 * @param hostIdFromToken
	 * @return true if the listing was deleted, false otherwise
	 */
	boolean deleteListing(Long id, Long hostIdFromToken);

	/**
	 * Retrieves a listing by its ID.
	 *
	 * @param id the ID of the listing
	 * @return the listing response DTO
	 */
	ListingResponseDto getListingById(Long id);

	/**
	 * Retrieves all listings with pagination and optional filtering.
	 *
	 * @param page the page number
	 * @param size the page size
	 * @param filter the listing filter criteria
	 * @return the listing list response DTO
	 */
	ListingListResponseDto getAllListings(int page, int size, ListingFilter filter);

	boolean archiveListing(Long id, Long hostId);
}
