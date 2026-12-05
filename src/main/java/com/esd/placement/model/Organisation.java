package com.esd.placement.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="Organisations") @Getter @Setter @NoArgsConstructor
public class Organisation {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; private String name; private String address;
}
