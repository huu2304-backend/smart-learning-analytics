package com.smartlearninganalytics.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(
    name = "test_questions",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_test_question",
        columnNames = {"test_id", "question_id"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // test_id FK → tests(id) ON DELETE CASCADE
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_tq_test"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Test test;

    // question_id FK → question_banks(id) ON DELETE RESTRICT
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_tq_question"))
    private QuestionBank question;
}
