package io.github.sever0x.listingservice.dto;

import io.github.sever0x.listingservice.domain.ListingType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ListingCreateRequestDto(
		@NotBlank(message = "Title must not be blank")
		@Size(min = 5, max = 255, message = "Title must be between 5 and 255 characters")
		String title,

		@Size(max = 2000, message = "Description must not exceed 2000 characters")
		String description,

		@NotNull(message = "Listing type must not be null")
		ListingType type,

		@NotNull(message = "Base price must not be null")
		@Positive(message = "Base price must be positive")
		BigDecimal basePrice,

		@NotNull(message = "Living space must not be null")
		@Positive(message = "Living space must be positive")
		Double livingSpace
) {
}
