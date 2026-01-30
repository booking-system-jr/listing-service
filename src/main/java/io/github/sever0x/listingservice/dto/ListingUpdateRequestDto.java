package io.github.sever0x.listingservice.dto;

import io.github.sever0x.listingservice.domain.ListingStatus;
import io.github.sever0x.listingservice.domain.ListingType;
import jakarta.annotation.Nullable;

import java.math.BigDecimal;

public record ListingUpdateRequestDto(
		@Nullable String title,
		@Nullable String description,
		@Nullable ListingType type,
		@Nullable BigDecimal basePrice,
		@Nullable Double livingSpace,
		@Nullable ListingStatus status
) {
}
