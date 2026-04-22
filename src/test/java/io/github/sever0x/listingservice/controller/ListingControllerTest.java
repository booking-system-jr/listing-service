package io.github.sever0x.listingservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.github.sever0x.listingservice.domain.ListingStatus;
import io.github.sever0x.listingservice.domain.ListingType;
import io.github.sever0x.listingservice.dto.ListingCreateRequestDto;
import io.github.sever0x.listingservice.dto.ListingListResponseDto;
import io.github.sever0x.listingservice.dto.ListingResponseDto;
import io.github.sever0x.listingservice.dto.ListingUpdateRequestDto;
import io.github.sever0x.listingservice.exception.GlobalExceptionHandler;
import io.github.sever0x.listingservice.exception.ListingNotFoundException;
import io.github.sever0x.listingservice.filter.ListingFilter;
import io.github.sever0x.listingservice.service.ListingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ListingControllerTest {

	private MockMvc mockMvc;

	private ObjectMapper objectMapper;

	@Mock
	private ListingService listingService;

	@InjectMocks
	private ListingController listingController;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(listingController).build();

		mockMvc = MockMvcBuilders.standaloneSetup(listingController)
				.setControllerAdvice(new GlobalExceptionHandler())
				.build();

		objectMapper = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());
	}

	@Test
	@DisplayName("POST /api/listings - success (HOST)")
	void createListing_success() throws Exception {
		ListingCreateRequestDto request = new ListingCreateRequestDto(
				"Nice place",
				"Cozy and central",
				ListingType.APARTMENT,
				new BigDecimal("100.00"),
				45.0
		);

		ListingResponseDto created = new ListingResponseDto(
				1L,
				123L,
				request.title(),
				request.description(),
				request.type(),
				request.basePrice(),
				request.livingSpace(),
				ListingStatus.ACTIVE,
				LocalDateTime.now(),
				LocalDateTime.now()
		);

		given(listingService.createListing(any(ListingCreateRequestDto.class), eq(123L))).willReturn(created);

		mockMvc.perform(post("/api/listings")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request))
						.header("X-User-Id", 123L)
						.header("X-User-Role", "ROLE_HOST"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.hostId").value(123))
				.andExpect(jsonPath("$.title").value("Nice place"));
	}

	@Test
	@DisplayName("POST /api/listings - forbidden for GUEST")
	void createListing_forbidden() throws Exception {
		ListingCreateRequestDto request = new ListingCreateRequestDto(
				"Nice place",
				"Cozy",
				ListingType.APARTMENT,
				new BigDecimal("100.00"),
				45.0
		);

		mockMvc.perform(post("/api/listings")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request))
						.header("X-User-Id", 123L)
						.header("X-User-Role", "GUEST"))
				.andExpect(status().isForbidden());
	}

	@Test
	@DisplayName("GET /api/listings/{id} - found (Public endpoint)")
	void getListingById_found() throws Exception {
		ListingResponseDto dto = new ListingResponseDto(
				2L,
				200L,
				"Title",
				"Desc",
				ListingType.ROOM,
				new BigDecimal("50.00"),
				12.0,
				ListingStatus.ACTIVE,
				LocalDateTime.now(),
				LocalDateTime.now()
		);

		given(listingService.getListingById(2L)).willReturn(dto);

		mockMvc.perform(get("/api/listings/2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(2))
				.andExpect(jsonPath("$.hostId").value(200));
	}

	@Test
	@DisplayName("GET /api/listings/{id} - not found")
	void getListingById_notFound() throws Exception {
		given(listingService.getListingById(999L)).willThrow(new ListingNotFoundException(999L));

		mockMvc.perform(get("/api/listings/999"))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("GET /api/listings - paginated and filtered")
	void getAllListings_paginated() throws Exception {
		ListingResponseDto dto1 = new ListingResponseDto(1L, 1L, "A", "a", ListingType.APARTMENT, new BigDecimal("10.00"), 100.0, ListingStatus.ACTIVE, LocalDateTime.now(), LocalDateTime.now());
		ListingResponseDto dto2 = new ListingResponseDto(2L, 2L, "B", "b", ListingType.ROOM, new BigDecimal("20.00"), 20.0, ListingStatus.ACTIVE, LocalDateTime.now(), LocalDateTime.now());

		ListingListResponseDto list = new ListingListResponseDto(List.of(dto1, dto2), 2L, 1, 0);

		given(listingService.getAllListings(anyInt(), anyInt(), any(ListingFilter.class))).willReturn(list);

		mockMvc.perform(get("/api/listings")
						.param("page", "0")
						.param("size", "10")
						.param("listingTypes", "APARTMENT", "ROOM"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items").isArray())
				.andExpect(jsonPath("$.totalItems").value(2));
	}

	@Test
	@DisplayName("PUT /api/listings/{id} - update success (HOST)")
	void updateListing_found() throws Exception {
		ListingUpdateRequestDto req = new ListingUpdateRequestDto("New Title", "New desc", ListingType.APARTMENT, new BigDecimal("150.00"), 60.0, null);
		ListingResponseDto updated = new ListingResponseDto(5L, 10L, "New Title", "New desc", ListingType.APARTMENT, new BigDecimal("150.00"), 60.0, ListingStatus.ACTIVE, LocalDateTime.now(), LocalDateTime.now());

		given(listingService.updateListing(eq(5L), any(ListingUpdateRequestDto.class), eq(10L))).willReturn(updated);

		mockMvc.perform(put("/api/listings/5")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(req))
						.header("X-User-Id", 10L)
						.header("X-User-Role", "ROLE_HOST"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(5))
				.andExpect(jsonPath("$.title").value("New Title"));
	}

	@Test
	@DisplayName("PUT /api/listings/{id} - update forbidden for GUEST")
	void updateListing_forbidden() throws Exception {
		ListingUpdateRequestDto req = new ListingUpdateRequestDto("New Title", "Desc", null, null, null, null);

		mockMvc.perform(put("/api/listings/5")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(req))
						.header("X-User-Id", 10L)
						.header("X-User-Role", "GUEST"))
				.andExpect(status().isForbidden());
	}

	@Test
	@DisplayName("DELETE /api/listings/{id} - success")
	void deleteListing_deleted() throws Exception {
		given(listingService.deleteListing(eq(7L), eq(7L))).willReturn(true);

		mockMvc.perform(delete("/api/listings/7")
						.header("X-User-Id", 7L)
						.header("X-User-Role", "ROLE_HOST"))
				.andExpect(status().isNoContent());
	}

	@Test
	@DisplayName("POST /api/listings/{id}/archive - success")
	void archiveListing_success() throws Exception {
		given(listingService.archiveListing(eq(8L), eq(8L))).willReturn(true);

		mockMvc.perform(post("/api/listings/8/archive")
						.header("X-User-Id", 8L)
						.header("X-User-Role", "ROLE_HOST"))
				.andExpect(status().isNoContent());
	}
}