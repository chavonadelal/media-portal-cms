package ru.mediaportal.cms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "episodes")
public class Episode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "podcast_id", nullable = false)
    private Podcast podcast;

    @Column(nullable = false)
    private int number;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 2048)
    private String audioUrl;

    @Column(nullable = false)
    private int durationSeconds;

    protected Episode() {
    }

    public Episode(int number, String title, String audioUrl, int durationSeconds) {
        this.number = number;
        this.title = title;
        this.audioUrl = audioUrl;
        this.durationSeconds = durationSeconds;
    }

    void attachTo(Podcast podcast) {
        this.podcast = podcast;
    }

    void updateFrom(Episode episode) {
        title = episode.title;
        audioUrl = episode.audioUrl;
        durationSeconds = episode.durationSeconds;
    }

    public int getNumber() {
        return number;
    }

    public String getTitle() {
        return title;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }
}
