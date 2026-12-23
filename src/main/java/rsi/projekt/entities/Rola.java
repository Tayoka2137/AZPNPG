package rsi.projekt.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "rola", schema = "wypozyczalnia", uniqueConstraints = {
        @UniqueConstraint(name = "nazwa", columnNames = {"nazwa"})
})
@Getter
@Setter
public class Rola {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_roli", nullable = false)
    private Integer idRoli;

    @Column(name = "nazwa", nullable = false, length = 30)
    private String nazwa;
}


