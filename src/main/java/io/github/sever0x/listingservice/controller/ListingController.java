package io.github.sever0x.listingservice.controller;

import io.github.sever0x.listingservice.dto.ListingCreationDto;
import io.github.sever0x.listingservice.dto.ListingListResponseDto;
import io.github.sever0x.listingservice.dto.ListingResponseDto;
import io.github.sever0x.listingservice.service.ListingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/listings")
@Tag(name = "Listings", description = "Operations about property listings")
public class ListingController {

	private final ListingService listingService;

	public ListingController(ListingService listingService) {
		this.listingService = listingService;
	}

	@Operation(summary = "Create a new listing")
	@PostMapping
	public ResponseEntity<ListingResponseDto> createListing(@Valid @RequestBody ListingCreationDto dto, UriComponentsBuilder uriBuilder) {
		ListingResponseDto created = listingService.createListing(dto);
		var location = uriBuilder.path("/api/listings/{id}").buildAndExpand(created.id()).toUri();
		HttpHeaders headers = new HttpHeaders();
		headers.setLocation(location);
		return new ResponseEntity<>(created, headers, HttpStatus.CREATED);
	}

	@Operation(summary = "Get listing by id")
	@GetMapping("/{id}")
	public ResponseEntity<ListingResponseDto> getListingById(
			@Parameter(description = "ID of the listing", required = true)
			@PathVariable Long id) {
		ListingResponseDto dto = listingService.getListingById(id);
		if (dto == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(dto);
	}

	@Operation(summary = "Get all listings (paginated)")
	@GetMapping
	public ResponseEntity<ListingListResponseDto> getAllListings(
			@Parameter(description = "Page index (0-based)") @RequestParam(defaultValue = "0") int page,
			@Parameter(description = "Page size (min. 1)") @RequestParam(defaultValue = "10") int size) {
		ListingListResponseDto list = listingService.getAllListings(page, size);
		return ResponseEntity.ok(list);
	}

}
