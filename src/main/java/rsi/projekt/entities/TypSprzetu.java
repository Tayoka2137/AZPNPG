package rsi.projekt.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "typ_sprzetu", schema = "wypozyczalnia", uniqueConstraints = {@UniqueConstraint(name = "nazwa",
        columnNames = {"nazwa"})})
public class TypSprzetu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_typu", nullable = false)
    private Integer id;

    @Column(name = "nazwa", nullable = false, length = 50)
    private String nazwa;


}