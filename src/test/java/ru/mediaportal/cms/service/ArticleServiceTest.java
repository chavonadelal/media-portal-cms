package ru.mediaportal.cms.service;

import org.junit.jupiter.api.Test;
import ru.mediaportal.cms.dto.ArticleRequest;
import ru.mediaportal.cms.model.Article;
import ru.mediaportal.cms.repository.ArticleRepository;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ArticleServiceTest {
    private final ArticleRepository repository = mock(ArticleRepository.class);
    private final ArticleService service = new ArticleService(repository);

    @Test
    void replacesAllFieldsOfExistingArticle() {
        var existing = new Article();
        existing.edit("Старое", "Текст", "Анна", LocalDate.of(2025, 1, 1));
        when(repository.findById(7L)).thenReturn(Optional.of(existing));
        var request = new ArticleRequest("Новое", "Новый текст", "Павел", LocalDate.of(2026, 3, 10));

        var response = service.update(7, request);

        assertThat(response.title()).isEqualTo(request.title());
        assertThat(response.author()).isEqualTo(request.author());
        assertThat(response.text()).isEqualTo(request.text());
        assertThat(response.publicationDate()).isEqualTo(request.publicationDate());
        assertThat(existing.getTitle()).isEqualTo(request.title());
    }

    @Test
    void failsToReadMissingArticle() {
        when(repository.findById(42L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(42))
                .isInstanceOf(ContentNotFoundException.class).hasMessageContaining("42");
    }

    @Test
    void deletesTheRequestedEntity() {
        Article article = new Article();
        when(repository.findById(1L)).thenReturn(Optional.of(article));
        service.delete(1);
        verify(repository).delete(article);
    }
}
