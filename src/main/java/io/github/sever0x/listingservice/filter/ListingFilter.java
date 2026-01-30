package io.github.sever0x.listingservice.filter;

import io.github.sever0x.listingservice.domain.ListingType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

/**
 * Filter criteria for searching listings.
 */
public class ListingFilter {
	@Schema(description = "Types of listings to filter by", example = "[\"APARTMENT\", \"HOUSE\", \"ROOM\"]")
	private List<ListingType> listingTypes;
	@Schema(description = "Minimum base price", example = "50.00")
	private BigDecimal basePriceMin;
	@Schema(description = "Maximum base price", example = "500.00")
	private BigDecimal basePriceMax;
	@Schema(description = "Minimum living space in square meters", example = "20.0")
	private Double livingSpaceMin;
	@Schema(description = "Maximum living space in square meters", example = "200.0")
	private Double livingSpaceMax;
	@Schema(description = "Host ID to filter listings by", example = "123")
	private Long hostId;

	public ListingFilter() {
	}

	public List<ListingType> getListingTypes() {
		return listingTypes;
	}

	public void setListingTypes(List<ListingType> listingTypes) {
		this.listingTypes = listingTypes;
	}

	public BigDecimal getBasePriceMin() {
		return basePriceMin;
	}

	public void setBasePriceMin(BigDecimal basePriceMin) {
		this.basePriceMin = basePriceMin;
	}

	public BigDecimal getBasePriceMax() {
		return basePriceMax;
	}

	public void setBasePriceMax(BigDecimal basePriceMax) {
		this.basePriceMax = basePriceMax;
	}

	public Double getLivingSpaceMin() {
		return livingSpaceMin;
	}

	public void setLivingSpaceMin(Double livingSpaceMin) {
		this.livingSpaceMin = livingSpaceMin;
	}

	public Double getLivingSpaceMax() {
		return livingSpaceMax;
	}

	public void setLivingSpaceMax(Double livingSpaceMax) {
		this.livingSpaceMax = livingSpaceMax;
	}

	public Long getHostId() {
		return hostId;
	}

	public void setHostId(Long hostId) {
		this.hostId = hostId;
	}
}
