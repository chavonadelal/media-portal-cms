package ru.mediaportal.cms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mediaportal.cms.model.Video;

public interface VideoRepository extends JpaRepository<Video, Long> {
}
