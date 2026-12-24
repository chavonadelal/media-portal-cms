package ru.mediaportal.cms.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Entity
@Table(name = "podcasts")
public class Podcast extends Content {
    @OneToMany(mappedBy = "podcast", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("number ASC")
    private List<Episode> episodes = new ArrayList<>();

    public List<Episode> getEpisodes() {
        return Collections.unmodifiableList(episodes);
    }

    public void replaceEpisodes(List<Episode> replacements) {
        // Сохраняем идентификаторы эпизодов с прежними номерами.
        Map<Integer, Episode> existing = episodes.stream()
                .collect(Collectors.toMap(Episode::getNumber, Function.identity()));
        for (Episode replacement : replacements) {
            Episode current = existing.remove(replacement.getNumber());
            if (current == null) {
                replacement.attachTo(this);
                episodes.add(replacement);
            } else {
                current.updateFrom(replacement);
            }
        }
        episodes.removeIf(episode -> existing.containsKey(episode.getNumber()));
    }
}
