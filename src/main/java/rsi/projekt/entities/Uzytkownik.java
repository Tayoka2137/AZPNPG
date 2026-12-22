package rsi.projekt.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "uzytkownik", schema = "wypozyczalnia", uniqueConstraints = {@UniqueConstraint(name = "login",
        columnNames = {"login"})})
public class Uzytkownik {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_user", nullable = false)
    private Integer id;

    @Column(name = "login", nullable = false, length = 50)
    private String login;

    @Column(name = "haslo_hash", nullable = false)
    private String hasloHash;

    @Column(name = "nazwa", nullable = false, length = 100)
    private String nazwa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_roli", nullable = false)
    private Rola idRoli;


}