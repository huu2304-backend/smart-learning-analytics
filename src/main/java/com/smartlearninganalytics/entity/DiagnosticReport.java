package com.smartlearninganalytics.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "diagnostic_reports",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_diagnostic_skill",
        columnNames = {"test_result_id", "weak_skill_id"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiagnosticReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // user_id FK → users(id) ON DELETE CASCADE
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_dr_user"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    // test_result_id FK → test_results(id) ON DELETE CASCADE
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_result_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_dr_result"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private TestResult testResult;

    // weak_skill_id FK → skill_tags(id) ON DELETE RESTRICT
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "weak_skill_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_dr_skill"))
    private SkillTag weakSkill;

    // DECIMAL(5,2) DEFAULT 0.00
    @Column(name = "mastery_score", nullable = false,
            precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal masteryScore = BigDecimal.ZERO;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
