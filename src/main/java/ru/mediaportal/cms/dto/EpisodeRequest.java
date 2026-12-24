package ru.mediaportal.cms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ru.mediaportal.cms.validation.HttpUrl;

public record EpisodeRequest(
        @NotNull @Positive @Schema(minimum = "1", example = "1") Integer number,
        @NotBlank @Size(min = 1, max = 255) @Schema(example = "Пилот") String title,
        @NotBlank @Size(min = 1, max = 2048) @HttpUrl
        @Schema(format = "uri", example = "https://example.org/pilot.mp3") String audioUrl,
        @NotNull @Positive @Schema(minimum = "1", example = "720") Integer durationSeconds
) {
}
