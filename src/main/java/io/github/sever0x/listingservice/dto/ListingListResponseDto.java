package io.github.sever0x.listingservice.dto;

import java.util.List;

public record ListingListResponseDto(
		List<ListingResponseDto> items,
		long totalItems,
		int totalPages,
		int currentPage
) {}
