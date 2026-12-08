package rsi.projekt.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "rola")
@Getter
@Setter
public class Rola {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idRoli;

    @Column(name = "nazwa", nullable = false, unique = true, length = 30)
    private String nazwa;

}
