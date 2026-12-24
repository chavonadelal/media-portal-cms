package ru.mediaportal.cms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "articles")
public class Article extends Content {
    @Column(nullable = false, columnDefinition = "text")
    private String text;

    @Column(nullable = false, length = 150)
    private String author;

    @Column(nullable = false)
    private LocalDate publicationDate;

    public void edit(String title, String text, String author, LocalDate publicationDate) {
        setTitle(title);
        this.text = text;
        this.author = author;
        this.publicationDate = publicationDate;
    }

    public String getText() {
        return text;
    }

    public String getAuthor() {
        return author;
    }

    public LocalDate getPublicationDate() {
        return publicationDate;
    }
}
