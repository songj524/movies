package com.du.quiz02.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String genre;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String filePath;

    public Movie(String content, String title, String genre) {
        this.content = content;
        this.title = title;
        this.genre = genre;
    }
}
