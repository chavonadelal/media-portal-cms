package ru.mediaportal.cms.dto;

import java.util.List;

public record PodcastResponse(Long id, String title, List<EpisodeResponse> episodes) implements ContentResponse {
}
