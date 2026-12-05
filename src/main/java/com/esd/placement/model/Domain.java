package com.esd.placement.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="Domains") @Getter @Setter @NoArgsConstructor
public class Domain {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="domain_id") private Long id; private String program; private Integer batch; private Integer capacity; private String qualification;
}
