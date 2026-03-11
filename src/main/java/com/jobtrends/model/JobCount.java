package com.jobtrends.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "job_counts",
    uniqueConstraints = @UniqueConstraint(columnNames = {"keyword_id", "source", "recorded_date"}))
public class JobCount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "keyword_id", nullable = false)
    private Keyword keyword;

    @Column(nullable = false, length = 100)
    private String source;

    @Column(nullable = false)
    private int count;

    @Column(name = "recorded_date", nullable = false)
    private LocalDate recordedDate;

    public JobCount() {}

    public JobCount(Keyword keyword, String source, int count, LocalDate recordedDate) {
        this.keyword = keyword;
        this.source = source;
        this.count = count;
        this.recordedDate = recordedDate;
    }

    public Long getId() { return id; }
    public Keyword getKeyword() { return keyword; }
    public String getSource() { return source; }
    public int getCount() { return count; }
    public LocalDate getRecordedDate() { return recordedDate; }
}
