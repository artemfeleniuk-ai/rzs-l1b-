package com.ua.vinylstore.web.dto;

import java.math.BigDecimal;

public record VinylCatalogDto(Long id, String albumTitle, String artist, String genre, BigDecimal price) { }
