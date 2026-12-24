package ru.mediaportal.cms.service;

import org.springframework.stereotype.Service;
import ru.mediaportal.cms.dto.ArticleRequest;
import ru.mediaportal.cms.dto.ArticleResponse;
import ru.mediaportal.cms.model.Article;
import ru.mediaportal.cms.model.ContentType;
import ru.mediaportal.cms.repository.ArticleRepository;

@Service
public class ArticleService extends ContentService<Article, ArticleRequest, ArticleResponse> {
    public ArticleService(ArticleRepository repository) {
        super(repository, Article::new, ContentType.ARTICLE);
    }

    @Override
    protected void apply(Article article, ArticleRequest request) {
        article.edit(request.title(), request.text(), request.author(), request.publicationDate());
    }

    @Override
    protected ArticleResponse toResponse(Article article) {
        return new ArticleResponse(article.getId(), article.getTitle(), article.getText(),
                article.getAuthor(), article.getPublicationDate());
    }
}
