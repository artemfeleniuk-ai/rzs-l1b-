package com.ua.vinylstore.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record VinylRecordRequest(
        @NotBlank(message = "Назва альбому не може бути порожньою") String albumTitle,
        @NotBlank(message = "Вкажіть виконавця") String artist,
        @NotBlank(message = "Вкажіть лейбл") String label,
        @NotNull(message = "Вкажіть ціну")
        @Positive(message = "Ціна має бути додатною") BigDecimal price,
        @Positive(message = "Рік випуску має бути додатним") int releaseYear,
        @NotBlank(message = "Вкажіть жанр") String genre,
        @Positive(message = "Тривалість має бути додатною") int durationMinutes,
        String coverUrl,
        String description
) { }
