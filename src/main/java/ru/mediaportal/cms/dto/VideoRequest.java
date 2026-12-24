package ru.mediaportal.cms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ru.mediaportal.cms.validation.HttpUrl;

public record VideoRequest(
        @NotBlank @Size(min = 1, max = 255) @Schema(example = "В студии") String title,
        @NotBlank @Size(min = 1, max = 2048) @HttpUrl
        @Schema(format = "uri", example = "https://example.org/studio.mp4") String url,
        @NotNull @Positive @Schema(minimum = "1", example = "180") Integer durationSeconds
) {
}
