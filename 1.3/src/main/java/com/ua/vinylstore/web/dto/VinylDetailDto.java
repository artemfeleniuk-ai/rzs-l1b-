package com.ua.vinylstore.web.dto;

import java.math.BigDecimal;

public record VinylDetailDto(Long id, String albumTitle, String artist, String label,
                             BigDecimal price, int releaseYear, String genre,
                             int durationMinutes, String coverUrl, String description) { }
