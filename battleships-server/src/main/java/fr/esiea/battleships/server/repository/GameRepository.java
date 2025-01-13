package fr.esiea.battleships.server.repository;

import fr.esiea.battleships.server.model.Game;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameRepository extends JpaRepository<Game, String> {
}