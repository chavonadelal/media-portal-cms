package ru.mediaportal.cms.repository;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mediaportal.cms.model.Podcast;

import java.util.List;

public interface PodcastRepository extends JpaRepository<Podcast, Long> {
    @Override
    @EntityGraph(attributePaths = "episodes")
    List<Podcast> findAll(Sort sort);
}
