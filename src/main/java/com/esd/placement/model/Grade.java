package com.esd.placement.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="Grades") @Getter @Setter @NoArgsConstructor
public class Grade {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="grade_id") private Long id; private String letterGrade; private Double gradePoints; private String comment;
}
