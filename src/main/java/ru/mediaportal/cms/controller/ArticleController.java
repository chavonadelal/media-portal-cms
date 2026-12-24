package ru.mediaportal.cms.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mediaportal.cms.dto.ArticleRequest;
import ru.mediaportal.cms.dto.ArticleResponse;
import ru.mediaportal.cms.service.ArticleService;
import ru.mediaportal.cms.service.PopularityService;

@RestController
@RequestMapping("/api/articles")
@Tag(name = "Статьи")
public class ArticleController extends ContentController<ArticleRequest, ArticleResponse> {
    public ArticleController(ArticleService service, PopularityService popularity) {
        super(service, popularity);
    }
}
