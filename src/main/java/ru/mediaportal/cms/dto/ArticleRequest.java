package ru.mediaportal.cms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ArticleRequest(
        @NotBlank @Size(min = 1, max = 255) @Schema(example = "Как записать интервью") String title,
        @NotBlank @Schema(example = "Сначала подготовьте вопросы.") String text,
        @NotBlank @Size(min = 1, max = 150) @Schema(example = "Анна Орлова") String author,
        @NotNull @Schema(example = "2026-03-20") LocalDate publicationDate
) {
}
