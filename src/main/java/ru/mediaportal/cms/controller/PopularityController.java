package ru.mediaportal.cms.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mediaportal.cms.dto.PopularContent;
import ru.mediaportal.cms.service.PopularityService;

import java.util.List;

@RestController
@RequestMapping("/api/popular")
@Tag(name = "Рейтинг")
public class PopularityController {
    private final PopularityService popularity;

    public PopularityController(PopularityService popularity) {
        this.popularity = popularity;
    }

    @GetMapping
    @Operation(summary = "Получить топ-10 материалов по просмотрам за последние 60 минут")
    public List<PopularContent> topTen() {
        return popularity.topTen();
    }
}
