package io.github.sever0x.listingservice.service;

import io.github.sever0x.listingservice.domain.Listing;
import io.github.sever0x.listingservice.dto.ListingCreationDto;
import io.github.sever0x.listingservice.dto.ListingListResponseDto;
import io.github.sever0x.listingservice.dto.ListingResponseDto;
import io.github.sever0x.listingservice.repository.ListingRepository;
import jakarta.annotation.Nullable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ListingServiceImpl implements ListingService {

	private final ListingRepository listingRepository;

	public ListingServiceImpl(ListingRepository listingRepository) {
		this.listingRepository = listingRepository;
	}

	@Override
	public ListingResponseDto createListing(ListingCreationDto listingCreationDto) {
		Listing listing = new Listing();
		listing.setHostId(listingCreationDto.hostId());
		listing.setTitle(listingCreationDto.title());
		listing.setDescription(listingCreationDto.description());
		listing.setType(listingCreationDto.type());
		listing.setBasePrice(listingCreationDto.basePrice());
		listing.setLivingSpace(listingCreationDto.livingSpace());

		Listing savedListing = listingRepository.save(listing);
		return mapToResponseDto(savedListing);
	}

	@Nullable
	@Override
	public ListingResponseDto getListingById(Long id) {
		return listingRepository.findById(id)
				.map(this::mapToResponseDto)
				.orElse(null);
	}

	@Override
	public ListingListResponseDto getAllListings(int page, int size) {
		var pageable = PageRequest.of(Math.max(0, page), Math.max(1, size));
		var pageResult = listingRepository.findAll(pageable);
		List<ListingResponseDto> items = pageResult.stream()
				.map(this::mapToResponseDto)
				.collect(Collectors.toList());
		return new ListingListResponseDto(items, pageResult.getTotalElements(), pageResult.getTotalPages(), pageResult.getNumber());
	}

	private ListingResponseDto mapToResponseDto(Listing entity) {
		return new ListingResponseDto(
				entity.getId(),
				entity.getHostId(),
				entity.getTitle(),
				entity.getDescription(),
				entity.getType(),
				entity.getBasePrice(),
				entity.getLivingSpace(),
				entity.getStatus(),
				entity.getCreatedAt()
		);
	}
}
