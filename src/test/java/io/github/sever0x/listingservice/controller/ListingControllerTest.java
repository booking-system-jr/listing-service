package io.github.sever0x.listingservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.github.sever0x.listingservice.dto.ListingListResponseDto;
import io.github.sever0x.listingservice.dto.ListingCreateRequestDto;
import io.github.sever0x.listingservice.dto.ListingResponseDto;
import io.github.sever0x.listingservice.domain.ListingStatus;
import io.github.sever0x.listingservice.domain.ListingType;
import io.github.sever0x.listingservice.dto.ListingUpdateRequestDto;
import io.github.sever0x.listingservice.filter.ListingFilter;
import io.github.sever0x.listingservice.service.ListingService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.core.MethodParameter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ListingControllerTest {

	private MockMvc mockMvc;

	private ObjectMapper objectMapper;

	private ListingService listingService;

	@BeforeEach
	void setUp() {
		listingService = Mockito.mock(ListingService.class);
		var controller = new ListingController(listingService);
		mockMvc = MockMvcBuilders.standaloneSetup(controller)
				.setCustomArgumentResolvers(new JwtArgumentResolver())
				.build();

		objectMapper = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());
	}

	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}

	private static RequestPostProcessor authAs(long userId, String role) {
		return request -> {
			Jwt jwt = new Jwt("token", Instant.now(), Instant.now().plusSeconds(3600), Map.of("alg", "none"), Map.of("userId", userId));
			JwtAuthenticationToken auth = new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority(role)));
			SecurityContextHolder.getContext().setAuthentication(auth);
			return request;
		};
	}

	@Test
	@DisplayName("POST /api/listings - success")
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
				LocalDateTime.now()
		);

		given(listingService.createListing(any(ListingCreateRequestDto.class), anyLong())).willReturn(created);

		mockMvc.perform(post("/api/listings")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request))
						.with(authAs(123L, "ROLE_HOST")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.title").value("Nice place"));
	}

	@Test
	@DisplayName("GET /api/listings/{id} - found")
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
		given(listingService.getListingById(999L)).willReturn(null);

		mockMvc.perform(get("/api/listings/999"))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("GET /api/listings - paginated and filtered")
	void getAllListings_paginated() throws Exception {
		ListingResponseDto dto1 = new ListingResponseDto(1L, 1L, "A", "a", ListingType.APARTMENT, new BigDecimal("10.00"), 100.0, ListingStatus.ACTIVE, LocalDateTime.now());
		ListingResponseDto dto2 = new ListingResponseDto(2L, 2L, "B", "b", ListingType.ROOM, new BigDecimal("20.00"), 20.0, ListingStatus.ACTIVE, LocalDateTime.now());

		ListingListResponseDto list = new ListingListResponseDto(List.of(dto1, dto2), 2L, 1, 0);

		given(listingService.getAllListings(anyInt(), anyInt(), any(ListingFilter.class))).willReturn(list);

		mockMvc.perform(get("/api/listings")
						.param("page", "0")
						.param("size", "10")
						.param("listingTypes", "APARTMENT", "ROOM"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items").isArray())
				.andExpect(jsonPath("$.totalItems").value(2))
				.andExpect(jsonPath("$.items[0].id").value(1))
				.andExpect(jsonPath("$.items[0].title").value("A"));
	}

	@Test
	@DisplayName("PUT /api/listings/{id} - update found")
	void updateListing_found() throws Exception {
		ListingUpdateRequestDto req = new ListingUpdateRequestDto("New", "New desc", ListingType.APARTMENT, new BigDecimal("150.00"), 60.0, null);
		ListingResponseDto updated = new ListingResponseDto(5L, 10L, "New", "New desc", ListingType.APARTMENT, new BigDecimal("150.00"), 60.0, ListingStatus.ACTIVE, LocalDateTime.now());

		given(listingService.updateListing(eq(5L), any(ListingUpdateRequestDto.class), anyLong())).willReturn(updated);

		mockMvc.perform(put("/api/listings/5")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(req))
						.with(authAs(10L, "ROLE_HOST")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(5))
				.andExpect(jsonPath("$.title").value("New"));
	}

	@Test
	@DisplayName("PUT /api/listings/{id} - update not found")
	void updateListing_notFound() throws Exception {
		ListingUpdateRequestDto req = new ListingUpdateRequestDto("X", "Y", ListingType.APARTMENT, new BigDecimal("1.00"), 1.0, null);
		given(listingService.updateListing(eq(42L), any(ListingUpdateRequestDto.class), anyLong())).willReturn(null);

		mockMvc.perform(put("/api/listings/42")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(req))
						.with(authAs(42L, "ROLE_HOST")) )
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("DELETE /api/listings/{id} - deleted")
	void deleteListing_deleted() throws Exception {
		when(listingService.deleteListing(eq(7L), anyLong())).thenReturn(true);

		mockMvc.perform(delete("/api/listings/7").with(authAs(7L, "ROLE_HOST")))
				.andExpect(status().isNoContent());
	}

	@Test
	@DisplayName("DELETE /api/listings/{id} - not found")
	void deleteListing_notFound() throws Exception {
		when(listingService.deleteListing(eq(999L), anyLong())).thenReturn(false);

		mockMvc.perform(delete("/api/listings/999").with(authAs(999L, "ROLE_HOST")))
				.andExpect(status().isNotFound());
	}

	private static class JwtArgumentResolver implements HandlerMethodArgumentResolver {
		@Override
		public boolean supportsParameter(MethodParameter parameter) {
			return JwtAuthenticationToken.class.isAssignableFrom(parameter.getParameterType());
		}

		@Override
		public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest, org.springframework.web.bind.support.WebDataBinderFactory binderFactory) throws Exception {
			return SecurityContextHolder.getContext().getAuthentication();
		}
	}
}
