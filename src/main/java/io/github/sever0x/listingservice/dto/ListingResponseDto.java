package io.github.sever0x.listingservice.dto;

import io.github.sever0x.listingservice.domain.ListingStatus;
import io.github.sever0x.listingservice.domain.ListingType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ListingResponseDto(
		Long id,
		Long hostId,
		String title,
		String description,
		ListingType type,
		BigDecimal basePrice,
		Double livingSpace,
		ListingStatus status,
		LocalDateTime createdAt,
		LocalDateTime updatedAt
) {
}
