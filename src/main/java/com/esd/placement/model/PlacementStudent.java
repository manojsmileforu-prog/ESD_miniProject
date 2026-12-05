package com.esd.placement.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="Placement_Student") @Getter @Setter @NoArgsConstructor
public class PlacementStudent {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @ManyToOne(optional=false) @JoinColumn(name="placement_id") private Placement placement; @ManyToOne(optional=false) @JoinColumn(name="student_id") private Student student; private String cvApplication; private String about; private Double gradeAtApplication; private String acceptance="PENDING"; private String comments; private LocalDateTime date;
}
