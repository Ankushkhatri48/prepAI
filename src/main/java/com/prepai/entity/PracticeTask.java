package com.prepai.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "practice_tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PracticeTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id", nullable = false)
    private Topic topic;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Platform platform;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Difficulty difficulty;

    @Column(nullable = false)
    private String url;

    @Column(nullable = false)
    @Builder.Default
    private boolean isCompleted = false;

    @Column(nullable = false)
    @Builder.Default
    private boolean unlocked = false;
}
