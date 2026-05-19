package com.juniorscenter.minikadimlar.entity;

import com.juniorscenter.minikadimlar.core.entities.BaseEntity;
import com.juniorscenter.minikadimlar.entity.enums.ContentAudience;
import jakarta.persistence.*;

@Entity
@Table(name = "contents")
public class Content extends BaseEntity {
    private static final double CHILDREN_READING_WORDS_PER_MINUTE = 80.0;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "contentAudience", nullable = false)
    @Enumerated(EnumType.STRING)
    private ContentAudience contentAudience;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "summary", nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Column(name = "text", nullable = false, columnDefinition = "TEXT")
    private String text;

    @Column(name = "photo", columnDefinition = "TEXT")
    private String photo;

    @Column(name = "reading_time")
    private Integer readingTime;

    public Content(){}


    public Content(Long id, ContentAudience contentAudience, String title, String summary, String text, String photo, Integer readingTime) {
        this.id = id;
        this.contentAudience = contentAudience;
        this.title = title;
        this.summary = summary;
        this.text = text;
        this.photo = photo;
        this.readingTime = readingTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ContentAudience getContentAudience() {
        return contentAudience;
    }

    public void setContentAudience(ContentAudience contentAudience) {
        this.contentAudience = contentAudience;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public Integer getReadingTime() {
        return readingTime;
    }

    public void setReadingTime(Integer readingTime) {
        this.readingTime = readingTime;
    }


    @PrePersist
    @PreUpdate
    public void calculateReadingTime() {
        this.readingTime = calculateReadingTime(text);
    }

    public static int calculateReadingTime(String text) {
        if (text == null || text.isBlank()) {
            return 1;
        }

        int wordCount = text.trim().split("\\s+").length;
        int minutes = (int) Math.ceil(wordCount / CHILDREN_READING_WORDS_PER_MINUTE);

        return Math.max(1, minutes);
    }
}
