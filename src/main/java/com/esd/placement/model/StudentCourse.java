package com.esd.placement.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="Student_Courses") @Getter @Setter @NoArgsConstructor
public class StudentCourse {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @ManyToOne(optional=false) @JoinColumn(name="student_id") private Student student; @ManyToOne(optional=false) @JoinColumn(name="course_id") private Course course; @ManyToOne @JoinColumn(name="grade_id") private Grade grade; private String comments;
}
