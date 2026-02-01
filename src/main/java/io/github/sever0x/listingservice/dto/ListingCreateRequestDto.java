package io.github.sever0x.listingservice.dto;

import io.github.sever0x.listingservice.domain.ListingType;

import java.math.BigDecimal;
import java.util.Objects;

public final class ListingCreateRequestDto {
	private final String title;
	private final String description;
	private final ListingType type;
	private final BigDecimal basePrice;
	private final Double livingSpace;
	private Long hostId;

	public ListingCreateRequestDto(
			String title,
			String description,
			ListingType type,
			BigDecimal basePrice,
			Double livingSpace,
			Long hostId
	) {
		this.title = title;
		this.description = description;
		this.type = type;
		this.basePrice = basePrice;
		this.livingSpace = livingSpace;
		this.hostId = hostId;
	}

	public String title() {
		return title;
	}

	public String description() {
		return description;
	}

	public ListingType type() {
		return type;
	}

	public BigDecimal basePrice() {
		return basePrice;
	}

	public Double livingSpace() {
		return livingSpace;
	}

	public Long hostId() {
		return hostId;
	}

	public void setHostId(Long hostId) {
		this.hostId = hostId;
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == this) return true;
		if (obj == null || obj.getClass() != this.getClass()) return false;
		var that = (ListingCreateRequestDto) obj;
		return Objects.equals(this.title, that.title) &&
		       Objects.equals(this.description, that.description) &&
		       Objects.equals(this.type, that.type) &&
		       Objects.equals(this.basePrice, that.basePrice) &&
		       Objects.equals(this.livingSpace, that.livingSpace) &&
		       Objects.equals(this.hostId, that.hostId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(title, description, type, basePrice, livingSpace, hostId);
	}

	@Override
	public String toString() {
		return "ListingCreateRequestDto[" +
		       "title=" + title + ", " +
		       "description=" + description + ", " +
		       "type=" + type + ", " +
		       "basePrice=" + basePrice + ", " +
		       "livingSpace=" + livingSpace + ", " +
		       "hostId=" + hostId + ']';
	}

}
