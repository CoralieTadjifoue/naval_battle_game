package fr.esiea.battleships.server.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Entity
@Table(name = "games")
public class Game {
    private static final Logger logger = LoggerFactory.getLogger(Game.class);

    @Id
    private String gameId;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, mappedBy = "game")
    private List<Ship> ships;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "board_id")
    private Board board;

    private boolean isGameOver;

    public Game() {
        this.ships = new ArrayList<>();
        this.board = new Board();
        this.isGameOver = false;
    }

    public Game(String gameId) {
        this();
        this.gameId = gameId;
        this.ships = initializeShips();

        // Set the game reference for each ship
        for (Ship ship : ships) {
            ship.setGame(this);
        }

        this.placeShips(); // Place ships on the board
    }

    private List<Ship> initializeShips() {
        logger.info("Initializing ships for game: {}", gameId);

        List<Ship> ships = new ArrayList<>();
        ships.add(new Ship("Aircraft Carrier", 4, this));
        ships.add(new Ship("Cruiser", 3, this));
        ships.add(new Ship("Destroyer", 2, this));
        ships.add(new Ship("Torpedo Boat", 1, this));

        logger.info("Ships initialized: {}", ships);
        return ships;
    }

    public void placeShips() {
        if (ships.isEmpty()) {
            logger.error("No ships available to place on the board for game: {}", gameId);
            throw new IllegalStateException("No ships available to place on the board");
        }

        logger.info("Placing ships on the board for game: {}", gameId);

        ships.get(0).placeShip(0, 0, true, board); // Aircraft Carrier (vertical)
        ships.get(1).placeShip(2, 2, false, board); // Cruiser (horizontal)
        ships.get(2).placeShip(4, 4, true, board); // Destroyer (vertical)
        ships.get(3).placeShip(6, 6, false, board); // Torpedo Boat (horizontal)

        logger.info("Ships placed on the board for game: {}", gameId);
    }

    public String fireAtTarget(String target) {
        int row = target.charAt(0) - 'A'; // Convert letter to row index (0-9)
        int col = Integer.parseInt(target.substring(1)) - 1; // Convert number to column index (0-9)

        Cell cell = board.getCell(row, col);
        if (cell.isHit()) {
            return "miss";
        }

        cell.setHit(true);

        for (Ship ship : ships) {
            if (ship.isAtPosition(row, col)) {
                ship.hit();
                if (ship.isSunk()) {
                    if (!areShipsLeft()) {
                        isGameOver = true;
                    }
                    return "sunk";
                }
                return "hit";
            }
        }

        return "miss";
    }

    public boolean areShipsLeft() {
        return ships.stream().anyMatch(ship -> !ship.isSunk());
    }

    // Getters and Setters
    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public Board getBoard() {
        return board;
    }

    public void setBoard(Board board) {
        this.board = board;
    }

    public List<Ship> getShips() {
        return ships;
    }

    public void setShips(List<Ship> ships) {
        this.ships = ships;
    }

    public boolean isGameOver() {
        return isGameOver;
    }

    public void setGameOver(boolean gameOver) {
        isGameOver = gameOver;
    }
}