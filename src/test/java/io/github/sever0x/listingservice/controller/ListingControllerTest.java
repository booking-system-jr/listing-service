package io.github.sever0x.listingservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.github.sever0x.listingservice.dto.ListingListResponseDto;
import io.github.sever0x.listingservice.dto.ListingCreateRequestDto;
import io.github.sever0x.listingservice.dto.ListingResponseDto;
import io.github.sever0x.listingservice.domain.ListingStatus;
import io.github.sever0x.listingservice.domain.ListingType;
import io.github.sever0x.listingservice.dto.ListingUpdateRequestDto;
import io.github.sever0x.listingservice.service.ListingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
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
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    @DisplayName("POST /api/listings - success")
    void createListing_success() throws Exception {
        ListingCreateRequestDto request = new ListingCreateRequestDto(
                "Nice place",
                "Cozy and central",
                ListingType.APARTMENT,
                new BigDecimal("100.00"),
                45.0,
                123L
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

        given(listingService.createListing(any(ListingCreateRequestDto.class))).willReturn(created);

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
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
    @DisplayName("GET /api/listings - paginated")
    void getAllListings_paginated() throws Exception {
        ListingResponseDto dto1 = new ListingResponseDto(1L, 1L, "A", "a", ListingType.HOUSE, new BigDecimal("10.00"), 100.0, ListingStatus.ACTIVE, LocalDateTime.now());
        ListingResponseDto dto2 = new ListingResponseDto(2L, 2L, "B", "b", ListingType.ROOM, new BigDecimal("20.00"), 20.0, ListingStatus.ACTIVE, LocalDateTime.now());

        ListingListResponseDto list = new ListingListResponseDto(List.of(dto1, dto2), 2, 1, 0);

        given(listingService.getAllListings(anyInt(), anyInt())).willReturn(list);

        mockMvc.perform(get("/api/listings").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.totalItems").value(2))
                .andExpect(jsonPath("$.items[0].id").value(1));
    }

    @Test
    @DisplayName("PUT /api/listings/{id} - update found")
    void updateListing_found() throws Exception {
        ListingCreateRequestDto req = new ListingCreateRequestDto("New", "New desc", ListingType.APARTMENT, new BigDecimal("150.00"), 60.0, 10L);
        ListingResponseDto updated = new ListingResponseDto(5L, 10L, "New", "New desc", ListingType.APARTMENT, new BigDecimal("150.00"), 60.0, ListingStatus.ACTIVE, LocalDateTime.now());

        given(listingService.updateListing(eq(5L), any(ListingUpdateRequestDto.class))).willReturn(updated);

        mockMvc.perform(put("/api/listings/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.title").value("New"));
    }

    @Test
    @DisplayName("PUT /api/listings/{id} - update not found")
    void updateListing_notFound() throws Exception {
        ListingCreateRequestDto req = new ListingCreateRequestDto("X", "Y", ListingType.APARTMENT, new BigDecimal("1.00"), 1.0, 1L);
        given(listingService.updateListing(eq(42L), any(ListingUpdateRequestDto.class))).willReturn(null);

        mockMvc.perform(put("/api/listings/42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/listings/{id} - deleted")
    void deleteListing_deleted() throws Exception {
        when(listingService.deleteListing(7L)).thenReturn(true);

        mockMvc.perform(delete("/api/listings/7"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /api/listings/{id} - not found")
    void deleteListing_notFound() throws Exception {
        when(listingService.deleteListing(999L)).thenReturn(false);

        mockMvc.perform(delete("/api/listings/999"))
                .andExpect(status().isNotFound());
    }
}
