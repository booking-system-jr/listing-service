package io.github.sever0x.listingservice.dto;

import io.github.sever0x.listingservice.domain.ListingType;

import java.math.BigDecimal;

public record ListingCreateRequestDto(
		String title,
		String description,
		ListingType type,
		BigDecimal basePrice,
		Double livingSpace,
		Long hostId
) {

}
