package com.example.identitypetservice.model.news;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

// Tách nội dung HTML khỏi bảng news để truy vấn danh sách tin được nhẹ.
@Entity
@Table(name = "news_contents")
@Getter
@Setter
@NoArgsConstructor
public class NewsContent {

    @Id
    @Column(name = "news_id")
    private UUID newsId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "news_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private News news;

    @NotBlank
    @Column(name = "content_html", nullable = false, columnDefinition = "text")
    private String contentHtml;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false, columnDefinition = "timestamp with time zone")
    @ColumnDefault("CURRENT_TIMESTAMP")
    private Instant updatedAt;
}
