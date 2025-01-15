package fr.esiea.battleships.server.controller;

import fr.esiea.battleships.server.model.Game;
import fr.esiea.battleships.server.model.Score;
import fr.esiea.battleships.server.service.GameService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class ScoreControllerTest {

    @InjectMocks
    private ScoreController scoreController;

    @Mock
    private GameService gameService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGetScore() {

        Game game = new Game("Player1-1", "Player1");


        game.fireAtTarget("A1");
        game.fireAtTarget("A2");
        game.fireAtTarget("A3");
        game.fireAtTarget("A4");
        game.fireAtTarget("A5");


        game.fireAtTarget("B1");
        game.fireAtTarget("B2");
        game.fireAtTarget("B3");


        game.fireAtTarget("A1");
        game.fireAtTarget("A2");
        game.fireAtTarget("A3");
        game.fireAtTarget("A4");
        game.fireAtTarget("A5");


        when(gameService.getGameById(any(String.class))).thenReturn(game);


        ResponseEntity<Score> result = scoreController.getScore("Player1-1");


        assertEquals(200, result.getStatusCodeValue());
        assertEquals("Player1-1", result.getBody().getGameId());
        assertEquals("Player1", result.getBody().getPlayerName());
        assertEquals(2, result.getBody().getHits()); // 2 hits
        assertEquals(6, result.getBody().getMisses()); // 6 misses
        assertEquals(0, result.getBody().getSunkShips()); // 0 sunk
    }

    @Test
    public void testGetScoreNotFound() {
        when(gameService.getGameById(any(String.class))).thenReturn(null);

        ResponseEntity<Score> result = scoreController.getScore("Player1-1");

        assertEquals(404, result.getStatusCodeValue());
    }
}