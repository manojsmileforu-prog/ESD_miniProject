package com.esd.placement.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="Placement") @Getter @Setter @NoArgsConstructor
public class Placement {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @ManyToOne(optional=false) @JoinColumn(name="organisation_id") private Organisation organisation; private String profile; private String description; private Integer intake; private Double minimumGrade;
}
