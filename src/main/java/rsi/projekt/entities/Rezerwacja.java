package rsi.projekt.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "rezerwacja", schema = "wypozyczalnia")
public class Rezerwacja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rezerwacji", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_user", nullable = false)
    private Uzytkownik uzytkownik;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_sprzetu", nullable = false)
    private Sprzet sprzet;

    @Column(name = "data_pocz", nullable = false)
    private LocalDate dataPocz;

    @JdbcTypeCode(SqlTypes.TINYINT)
    @Column(name = "czas_rez", nullable = false, columnDefinition = "TINYINT UNSIGNED")
    private Byte czasRez;

    @Column(name = "data_zwrotu")
    private LocalDate dataZwrotu;

    @Column(name = "status_rez", nullable = false,
            columnDefinition = "ENUM('aktywna','wydana','zwrocona','anulowana')")
    private String statusRez;

    @Column(name = "sprzet_zajety", insertable = false, updatable = false)
    private Integer sprzetZajety;
}