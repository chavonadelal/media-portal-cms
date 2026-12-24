package ru.mediaportal.cms.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mediaportal.cms.dto.VideoRequest;
import ru.mediaportal.cms.dto.VideoResponse;
import ru.mediaportal.cms.service.VideoService;
import ru.mediaportal.cms.service.PopularityService;

@RestController
@RequestMapping("/api/videos")
@Tag(name = "Видео")
public class VideoController extends ContentController<VideoRequest, VideoResponse> {
    public VideoController(VideoService service, PopularityService popularity) {
        super(service, popularity);
    }
}
