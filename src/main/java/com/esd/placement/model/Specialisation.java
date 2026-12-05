package com.esd.placement.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="Specialisation") @Getter @Setter @NoArgsConstructor
public class Specialisation {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(unique=true,nullable=false) private String code; private String name; private String description; private Integer year; private Integer creditsRequired;
}
