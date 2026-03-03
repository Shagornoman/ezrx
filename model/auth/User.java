package com.example.ezrx.model.auth;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @Column(name = "user_id", length = 100, unique = true, nullable = false)
    private String userId;

    @Column(name="password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "question_one")
    private String questionOne;

    @Column(name = "answer_one", nullable = false, length = 255)
    private String answerOne;

    @Column(name = "question_two")
    private String questionTwo;

    @Column(name = "answer_two", nullable = false, length = 255)
    private String answerTwo;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
