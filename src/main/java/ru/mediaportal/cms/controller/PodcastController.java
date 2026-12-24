package ru.mediaportal.cms.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mediaportal.cms.dto.PodcastRequest;
import ru.mediaportal.cms.dto.PodcastResponse;
import ru.mediaportal.cms.service.PodcastService;
import ru.mediaportal.cms.service.PopularityService;

@RestController
@RequestMapping("/api/podcasts")
@Tag(name = "Подкасты")
public class PodcastController extends ContentController<PodcastRequest, PodcastResponse> {
    public PodcastController(PodcastService service, PopularityService popularity) {
        super(service, popularity);
    }
}
