package ru.mediaportal.cms.dto;

import java.time.LocalDate;

public record ArticleResponse(Long id, String title, String text, String author, LocalDate publicationDate)
        implements ContentResponse {
}
