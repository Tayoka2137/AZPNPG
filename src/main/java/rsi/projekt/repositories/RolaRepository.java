package rsi.projekt.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rsi.projekt.entities.Rola;

import java.util.List;
import java.util.Optional;

public interface RolaRepository extends JpaRepository<Rola, Integer> {
    List<Rola> findAllByOrderByIdRoliDesc();
    Optional<Rola> findByNazwa(String nazwa);
}
