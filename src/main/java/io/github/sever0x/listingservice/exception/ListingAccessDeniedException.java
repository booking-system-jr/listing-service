package io.github.sever0x.listingservice.exception;

public class ListingAccessDeniedException extends RuntimeException {

	public ListingAccessDeniedException() {
		super("Access denied: you are not the owner of this listing");
	}
}
