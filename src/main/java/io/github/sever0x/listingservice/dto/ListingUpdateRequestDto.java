package io.github.sever0x.listingservice.dto;

import io.github.sever0x.listingservice.domain.ListingStatus;
import io.github.sever0x.listingservice.domain.ListingType;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ListingUpdateRequestDto(
		@Nullable
		@Size(min = 5, max = 255, message = "Title must be between 5 and 255 characters")
		String title,

		@Nullable
		@Size(max = 2000, message = "Description must not exceed 2000 characters")
		String description,

		@Nullable ListingType type,

		@Nullable
		@Positive(message = "Base price must be positive")
		BigDecimal basePrice,

		@Nullable
		@Positive(message = "Living space must be positive")
		Double livingSpace,

		@Nullable ListingStatus status
) {
}
