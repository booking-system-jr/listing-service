package io.github.sever0x.listingservice.service;

import io.github.sever0x.listingservice.dto.ListingCreationDto;
import io.github.sever0x.listingservice.dto.ListingListResponseDto;
import io.github.sever0x.listingservice.dto.ListingResponseDto;

/**
 * Service interface for managing listings.
 */
public interface ListingService {

	/**
	 * Creates a new listing.
	 *
	 * @param listingCreationDto the DTO containing listing creation data
	 * @return the created listing response DTO
	 */
	ListingResponseDto createListing(ListingCreationDto listingCreationDto);

	/**
	 * Retrieves a listing by its ID.
	 *
	 * @param id the ID of the listing
	 * @return the listing response DTO
	 */
	ListingResponseDto getListingById(Long id);

	/**
	 * Retrieves all listings with pagination.
	 *
	 * @param page the page number
	 * @param size the size of the page
	 * @return the listing list response DTO
	 */
	ListingListResponseDto getAllListings(int page, int size);
}
