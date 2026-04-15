package io.github.sever0x.listingservice.exception;

public class ListingNotFoundException extends RuntimeException {

	public ListingNotFoundException(Long id) {
		super("Listing not found: " + id);
	}
}
