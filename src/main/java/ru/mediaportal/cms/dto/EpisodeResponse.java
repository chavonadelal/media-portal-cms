package ru.mediaportal.cms.dto;

public record EpisodeResponse(int number, String title, String audioUrl, int durationSeconds) {
}
