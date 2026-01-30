package io.github.sever0x.listingservice.service;

import io.github.sever0x.listingservice.dto.ListingCreationDto;
import io.github.sever0x.listingservice.dto.ListingListResponseDto;
import io.github.sever0x.listingservice.dto.ListingResponseDto;

public interface ListingService {

	ListingResponseDto createListing(ListingCreationDto listingCreationDto);

	ListingResponseDto getListingById(Long id);

	ListingListResponseDto getAllListings(int page, int size);
}
