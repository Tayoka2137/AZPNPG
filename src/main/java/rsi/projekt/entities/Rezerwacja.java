package rsi.projekt.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "rezerwacja", schema = "wypozyczalnia", uniqueConstraints = {@UniqueConstraint(name = "ux_sprzet_zajety",
        columnNames = {"sprzet_zajety"})})
public class Rezerwacja {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rezerwacji", nullable = false)
    private Integer id;

    @Column(name = "data_pocz", nullable = false)
    private LocalDate dataPocz;

    @Column(name = "czas_rez", nullable = false)
    private Byte czasRez;

    @Column(name = "data_zwrotu")
    private LocalDate dataZwrotu;

    @Lob
    @Column(name = "status_rez", nullable = false)
    private String statusRez;

    @Column(name = "sprzet_zajety")
    private Integer sprzetZajety;


}