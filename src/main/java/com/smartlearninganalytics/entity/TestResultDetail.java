package com.smartlearninganalytics.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(
    name = "test_result_details",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_result_question",
        columnNames = {"test_result_id", "question_id"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestResultDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // test_result_id FK → test_results(id) ON DELETE CASCADE
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_result_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_trd_result"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private TestResult testResult;

    // question_id FK → question_banks(id) ON DELETE RESTRICT
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_trd_question"))
    private QuestionBank question;

    @Column(name = "is_correct", nullable = false)
    private Boolean isCorrect;
}
