package com.esd.placement.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="Courses") @Getter @Setter @NoArgsConstructor
public class Course {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="course_id") private Long id; @Column(unique=true,nullable=false) private String courseCode; private String name; private Integer credits;
}
