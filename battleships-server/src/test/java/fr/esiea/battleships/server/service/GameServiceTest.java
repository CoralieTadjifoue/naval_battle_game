package fr.esiea.battleships.server.service;

import fr.esiea.battleships.server.model.CreateGameResponse;
import fr.esiea.battleships.server.model.FireResponse;
import fr.esiea.battleships.server.model.Game;
import fr.esiea.battleships.server.repository.GameRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class GameServiceTest {

    @InjectMocks
    private GameService gameService;

    @Mock
    private GameRepository gameRepository;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testCreateGame() {
        when(gameRepository.save(any(Game.class))).thenReturn(new Game("Player1-1", "Player1"));

        CreateGameResponse response = gameService.createGame("Player1", 1);

        assertEquals("Player1-1", response.getGameId());
        assertEquals("Game created successfully", response.getMessage());
        verify(gameRepository, times(1)).save(any(Game.class));
    }

    @Test
    public void testFireAtTarget() {
        Game game = new Game("Player1-1", "Player1");
        when(gameRepository.findById(any(String.class))).thenReturn(Optional.of(game));
        when(gameRepository.save(any(Game.class))).thenReturn(game);

        FireResponse response = gameService.fireAtTarget("Player1-1", "A1");

        assertEquals("Fired at A1|sunkCount:0", response.getMessage());
        verify(gameRepository, times(1)).findById(any(String.class));
        verify(gameRepository, times(1)).save(any(Game.class));
    }

    @Test
    public void testStopGame() {
        doNothing().when(gameRepository).deleteById(any(String.class));

        gameService.stopGame("Player1-1");

        verify(gameRepository, times(1)).deleteById(any(String.class));
    }

    @Test
    public void testGetGameById() {
        Game game = new Game("Player1-1", "Player1");
        when(gameRepository.findById(any(String.class))).thenReturn(Optional.of(game));

        Game result = gameService.getGameById("Player1-1");

        assertEquals("Player1-1", result.getGameId());
        assertEquals("Player1", result.getPlayerName());
        verify(gameRepository, times(1)).findById(any(String.class));
    }
}