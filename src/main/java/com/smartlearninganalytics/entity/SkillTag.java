package com.smartlearninganalytics.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "skill_tags")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillTag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tag_name", nullable = false, unique = true, length = 100)
    private String name;
}
