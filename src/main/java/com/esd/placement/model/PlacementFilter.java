package com.esd.placement.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="Placement_Filter") @Getter @Setter @NoArgsConstructor
public class PlacementFilter {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @ManyToOne(optional=false) @JoinColumn(name="placement_id") private Placement placement; @ManyToOne @JoinColumn(name="specialisation_id") private Specialisation specialisation; @ManyToOne @JoinColumn(name="domain_id") private Domain domain;
}
