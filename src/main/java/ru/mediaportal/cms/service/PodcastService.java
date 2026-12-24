package ru.mediaportal.cms.service;

import org.springframework.stereotype.Service;
import ru.mediaportal.cms.dto.EpisodeRequest;
import ru.mediaportal.cms.dto.EpisodeResponse;
import ru.mediaportal.cms.dto.PodcastRequest;
import ru.mediaportal.cms.dto.PodcastResponse;
import ru.mediaportal.cms.model.ContentType;
import ru.mediaportal.cms.model.Episode;
import ru.mediaportal.cms.model.Podcast;
import ru.mediaportal.cms.repository.PodcastRepository;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

@Service
public class PodcastService extends ContentService<Podcast, PodcastRequest, PodcastResponse> {
    public PodcastService(PodcastRepository repository) {
        super(repository, Podcast::new, ContentType.PODCAST);
    }

    @Override
    protected void apply(Podcast podcast, PodcastRequest request) {
        Set<Integer> numbers = new HashSet<>();
        for (EpisodeRequest episode : request.episodes()) {
            if (!numbers.add(episode.number())) {
                throw new DuplicateEpisodeException(episode.number());
            }
        }
        podcast.setTitle(request.title());
        podcast.replaceEpisodes(request.episodes().stream()
                .map(e -> new Episode(e.number(), e.title(), e.audioUrl(), e.durationSeconds()))
                .toList());
    }

    @Override
    protected PodcastResponse toResponse(Podcast podcast) {
        var episodes = podcast.getEpisodes().stream()
                .sorted(Comparator.comparingInt(Episode::getNumber))
                .map(e -> new EpisodeResponse(e.getNumber(), e.getTitle(), e.getAudioUrl(), e.getDurationSeconds()))
                .toList();
        return new PodcastResponse(podcast.getId(), podcast.getTitle(), episodes);
    }
}
