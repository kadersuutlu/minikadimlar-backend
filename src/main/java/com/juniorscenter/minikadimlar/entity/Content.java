package com.juniorscenter.minikadimlar.entity;

import com.juniorscenter.minikadimlar.core.entities.BaseEntity;
import com.juniorscenter.minikadimlar.entity.enums.ContentAudience;
import jakarta.persistence.*;

@Entity
@Table(name = "contents")
public class Content extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "contentAudience", nullable = false)
    @Enumerated(EnumType.STRING)
    private ContentAudience contentAudience;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "summary", nullable = false)
    private String summary;

    @Column(name = "text", nullable = false)
    private String text;

    @Column(name = "photo")
    private String photo;

    public Content(){}


    public Content(Long id, ContentAudience contentAudience, String title, String summary, String text, String photo) {
        this.id = id;
        this.contentAudience = contentAudience;
        this.title = title;
        this.summary = summary;
        this.text = text;
        this.photo = photo;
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
}
