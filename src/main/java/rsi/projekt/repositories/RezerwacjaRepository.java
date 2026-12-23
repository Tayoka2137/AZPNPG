package rsi.projekt.repositories;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import rsi.projekt.entities.Rezerwacja;

import java.util.List;

public interface RezerwacjaRepository extends JpaRepository<Rezerwacja, Integer> {
    @EntityGraph(attributePaths = {"uzytkownik", "sprzet"})
    List<Rezerwacja> findAllByUzytkownik_LoginOrderByIdDesc(String login);

    @EntityGraph(attributePaths = {"uzytkownik", "sprzet"})
    List<Rezerwacja> findAllByOrderByIdDesc();
    List<Rezerwacja> findAllBySprzet_IdAndStatusRezIn(Integer idSprzetu, List<String> statusy);
}
