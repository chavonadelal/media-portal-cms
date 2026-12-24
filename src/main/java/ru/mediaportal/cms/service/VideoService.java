package ru.mediaportal.cms.service;

import org.springframework.stereotype.Service;
import ru.mediaportal.cms.dto.VideoRequest;
import ru.mediaportal.cms.dto.VideoResponse;
import ru.mediaportal.cms.model.ContentType;
import ru.mediaportal.cms.model.Video;
import ru.mediaportal.cms.repository.VideoRepository;

@Service
public class VideoService extends ContentService<Video, VideoRequest, VideoResponse> {
    public VideoService(VideoRepository repository) {
        super(repository, Video::new, ContentType.VIDEO);
    }

    @Override
    protected void apply(Video video, VideoRequest request) {
        video.edit(request.title(), request.url(), request.durationSeconds());
    }

    @Override
    protected VideoResponse toResponse(Video video) {
        return new VideoResponse(video.getId(), video.getTitle(), video.getUrl(), video.getDurationSeconds());
    }
}
