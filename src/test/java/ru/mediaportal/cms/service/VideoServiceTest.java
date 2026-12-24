package ru.mediaportal.cms.service;

import org.junit.jupiter.api.Test;
import ru.mediaportal.cms.dto.VideoRequest;
import ru.mediaportal.cms.model.Video;
import ru.mediaportal.cms.repository.VideoRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VideoServiceTest {
    private final VideoRepository repository = mock(VideoRepository.class);
    private final VideoService service = new VideoService(repository);
    private final VideoRequest request = new VideoRequest("В студии", "https://example.org/studio.mp4", 95);

    @Test
    void retainsUrlAndDurationInSeconds() {
        when(repository.save(any(Video.class))).thenAnswer(call -> call.getArgument(0));
        var result = service.create(request);
        assertThat(result.title()).isEqualTo(request.title());
        assertThat(result.durationSeconds()).isEqualTo(95);
        assertThat(result.url()).isEqualTo(request.url());
        verify(repository).save(any(Video.class));
    }

    @Test
    void updateDoesNotCreateAMissingVideo() {
        assertThatThrownBy(() -> service.update(3, request)).isInstanceOf(ContentNotFoundException.class);
        verify(repository, never()).save(any());
    }
}
