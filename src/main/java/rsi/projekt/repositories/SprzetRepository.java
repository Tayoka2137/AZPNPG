package rsi.projekt.repositories;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import rsi.projekt.entities.Sprzet;

import java.util.List;

public interface SprzetRepository extends JpaRepository<Sprzet, Integer> {
    @EntityGraph(attributePaths = {"typSprzetu"})
    List<Sprzet> findAllByOrderByIdDesc();
}
