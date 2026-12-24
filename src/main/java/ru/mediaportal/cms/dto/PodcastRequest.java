package ru.mediaportal.cms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PodcastRequest(
        @NotBlank @Size(min = 1, max = 255) @Schema(example = "За микрофоном") String title,
        @NotNull @Schema(description = "Полный список эпизодов с уникальными номерами. Допускается пустой список.")
        List<@NotNull @Valid EpisodeRequest> episodes
) {
}
