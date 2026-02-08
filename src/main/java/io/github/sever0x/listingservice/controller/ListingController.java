package io.github.sever0x.listingservice.controller;

import io.github.sever0x.listingservice.dto.ListingCreateRequestDto;
import io.github.sever0x.listingservice.dto.ListingListResponseDto;
import io.github.sever0x.listingservice.dto.ListingResponseDto;
import io.github.sever0x.listingservice.dto.ListingUpdateRequestDto;
import io.github.sever0x.listingservice.filter.ListingFilter;
import io.github.sever0x.listingservice.service.ListingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/listings")
@Tag(name = "Listings", description = "Operations about property listings")
public class ListingController {

	public static final String ROLE_HOST = "ROLE_HOST";
	public static final String HEADER_USER_ID = "X-User-Id";
	public static final String HEADER_USER_ROLE = "X-User-Role";

	private final ListingService listingService;

	public ListingController(ListingService listingService) {
		this.listingService = listingService;
	}

	@Operation(summary = "Create a new listing")
	@PostMapping
	public ResponseEntity<ListingResponseDto> createListing(
			@Valid @RequestBody ListingCreateRequestDto dto,
			UriComponentsBuilder uriBuilder,
			@RequestHeader(HEADER_USER_ID) Long hostId,
			@RequestHeader(HEADER_USER_ROLE) String role
	) {
		checkHostRole(role);
		ListingResponseDto created = listingService.createListing(dto, hostId);
		var location = uriBuilder.path("/api/listings/{id}").buildAndExpand(created.id()).toUri();
		HttpHeaders headers = new HttpHeaders();
		headers.setLocation(location);
		return new ResponseEntity<>(created, headers, HttpStatus.CREATED);
	}

	@Operation(summary = "Update an existing listing")
	@PutMapping("/{id}")
	public ResponseEntity<ListingResponseDto> updateListing(
			@Parameter(description = "ID of the listing to update", required = true)
			@PathVariable Long id,
			@Valid @RequestBody ListingUpdateRequestDto dto,
			@RequestHeader(HEADER_USER_ID) Long hostId,
			@RequestHeader(HEADER_USER_ROLE) String role
	) {
		checkHostRole(role);
		try {
			ListingResponseDto updated = listingService.updateListing(id, dto, hostId);
			return updated == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(updated);
		} catch (ResponseStatusException e) {
			return ResponseEntity.status(e.getStatusCode()).build();
		}
	}

	@Operation(summary = "Delete a listing by id")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteListing(
			@Parameter(description = "ID of the listing to delete", required = true)
			@PathVariable Long id,
			@RequestHeader(HEADER_USER_ID) Long hostId,
			@RequestHeader(HEADER_USER_ROLE) String role
	) {
		checkHostRole(role);
		boolean deleted = listingService.deleteListing(id, hostId);
		return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
	}

	@Operation(summary = "Get listing by id")
	@GetMapping("/{id}")
	public ResponseEntity<ListingResponseDto> getListingById(
			@Parameter(description = "ID of the listing", required = true)
			@PathVariable Long id
	) {
		ListingResponseDto dto = listingService.getListingById(id);
		return dto == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(dto);
	}

	@Operation(summary = "Get all listings (paginated)")
	@GetMapping
	public ResponseEntity<ListingListResponseDto> getAllListings(
			@ParameterObject ListingFilter filter,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size
	) {
		ListingListResponseDto list = listingService.getAllListings(page, size, filter);
		return ResponseEntity.ok(list);
	}

	@Operation(summary = "Archive a listing by id")
	@PostMapping("/{id}/archive")
	public ResponseEntity<Void> archiveListing(
			@Parameter(description = "ID of the listing to archive", required = true)
			@PathVariable Long id,
			@RequestHeader(HEADER_USER_ID) Long hostId,
			@RequestHeader(HEADER_USER_ROLE) String role
	) {
		checkHostRole(role);
		try {
			boolean archived = listingService.archiveListing(id, hostId);
			return archived ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
		} catch (ResponseStatusException e) {
			return ResponseEntity.status(e.getStatusCode()).build();
		}
	}

	/**
	 * Helper method to check if the user has the HOST role.
	 * If not, it throws a 403 Forbidden response.
	 */
	private void checkHostRole(String role) {
		if (!ListingController.ROLE_HOST.equalsIgnoreCase(role)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, String.format("Only %s can perform this action", ROLE_HOST));
		}
	}

}
