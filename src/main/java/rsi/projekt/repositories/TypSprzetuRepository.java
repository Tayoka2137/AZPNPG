package rsi.projekt.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rsi.projekt.entities.TypSprzetu;

import java.util.List;

public interface TypSprzetuRepository extends JpaRepository<TypSprzetu, Integer> {
    List<TypSprzetu> findAllByOrderByNazwaAsc();
    boolean existsByNazwaIgnoreCase(String nazwa);
}
