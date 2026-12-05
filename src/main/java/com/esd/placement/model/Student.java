package com.esd.placement.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="Students") @Getter @Setter @NoArgsConstructor
public class Student {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="student_id") private Long id;
 @Column(unique=true,nullable=false) private String rollNumber; private String firstName; private String lastName;
 @Column(unique=true,nullable=false) private String email; private String photographPath; private Double cgpa; private Integer totalCredits; private Integer graduationYear;
 @ManyToOne @JoinColumn(name="domain_id") private Domain domain; @ManyToOne @JoinColumn(name="specialisation_id") private Specialisation specialisation;
}
