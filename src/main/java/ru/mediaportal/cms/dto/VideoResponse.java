package ru.mediaportal.cms.dto;

public record VideoResponse(Long id, String title, String url, int durationSeconds) implements ContentResponse {
}
