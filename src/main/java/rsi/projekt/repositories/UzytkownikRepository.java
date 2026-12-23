package rsi.projekt.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rsi.projekt.entities.Uzytkownik;

import java.util.Optional;

public interface UzytkownikRepository extends JpaRepository<Uzytkownik, Integer> {
    Optional<Uzytkownik> findByLogin(String login);
    public boolean existsByLoginIgnoreCase(String nazwa);

    boolean existsByLogin(String login);
}
