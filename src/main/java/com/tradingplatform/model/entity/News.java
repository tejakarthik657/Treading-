package com.tradingplatform.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "news", indexes = {
    @Index(name = "idx_news_published", columnList = "published_at"),
    @Index(name = "idx_news_company", columnList = "company_id,published_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class News {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false, length = 500)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    @Column(columnDefinition = "TEXT")
    private String summary;
    
    private String category;
    private String sentiment;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;
    
    @Column(name = "companies_mentioned", columnDefinition = "jsonb")
    @Convert(converter = com.tradingplatform.util.ListToJsonConverter.class)
    private List<UUID> companiesMentioned;
    
    private String source;
    private String author;
    
    @Column(name = "thumbnail_url")
    private String thumbnailUrl;
    
    private String url;
    
    @Column(name = "impact_score")
    private Integer impactScore;
    
    @Column(name = "published_at", nullable = false)
    private LocalDateTime publishedAt;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
