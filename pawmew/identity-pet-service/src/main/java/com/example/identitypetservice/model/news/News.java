package com.example.identitypetservice.model.news;

import com.example.identitypetservice.model.news.enums.NewsStatus;
import com.example.identitypetservice.model.user_and_pet.AnimalCategory;
import com.example.identitypetservice.model.user_and_pet.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "news",
        indexes = @Index(columnList = "status, published_at"),
        check = @CheckConstraint(name = "chk_news_published_at",
                constraint = "status <> 'PUBLISHED' or published_at is not null"))
@Getter
@Setter
@NoArgsConstructor
public class News {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "news_category_id", nullable = false)
    private NewsCategory newsCategory;

    // null: bài viết chung, không gắn với loài nào
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "animal_category_id")
    private AnimalCategory animalCategory;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @NotBlank
    @Size(max = 255)
    @Column(nullable = false, length = 255)
    private String title;

    @NotBlank
    @Size(max = 280)
    @Column(nullable = false, length = 280, unique = true)
    private String slug;

    @Size(max = 500)
    @Column(length = 500)
    private String summary;

    @Size(max = 500)
    @Column(name = "thumbnail_url", length = 500)
    private String thumbnailUrl;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @ColumnDefault("'DRAFT'")
    private NewsStatus status = NewsStatus.DRAFT;

    @NotNull
    @PositiveOrZero
    @Column(name = "view_count", nullable = false)
    @ColumnDefault("0")
    private Long viewCount = 0L;

    @NotNull
    @Column(name = "is_featured", nullable = false)
    @ColumnDefault("false")
    private Boolean isFeatured = false;

    @Column(name = "published_at", columnDefinition = "timestamp with time zone")
    private Instant publishedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false,
            columnDefinition = "timestamp with time zone")
    @ColumnDefault("CURRENT_TIMESTAMP")
    private Instant createdAt;
}
