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
    private int hits = 0;
    private int misses = 0;
    private int sunkShips = 0;
    private String playerName;

    public Game() {
        this.ships = new ArrayList<>();
        this.board = new Board();
        this.isGameOver = false;
    }

    public Game(String gameId, String playerName) {
        this();
        this.gameId = gameId;
        this.playerName = playerName;
        this.ships = initializeShips();

        for (Ship ship : ships) {
            ship.setGame(this);
        }

        this.placeShips();
    }

    private List<Ship> initializeShips() {
        logger.info("Initializing ships for game: {}", gameId);

        List<Ship> ships = new ArrayList<>();
        ships.add(new Ship("Aircraft Carrier", 4, this));
        ships.add(new Ship("Cruiser", 3, this));
        ships.add(new Ship("Cruiser", 3, this));
        ships.add(new Ship("Destroyer", 2, this));
        ships.add(new Ship("Destroyer", 2, this));
        ships.add(new Ship("Destroyer", 2, this));
        ships.add(new Ship("Torpedo Boat", 1, this));
        ships.add(new Ship("Torpedo Boat", 1, this));
        ships.add(new Ship("Torpedo Boat", 1, this));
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


        ships.get(0).placeShip(0, 0, true, board);
        ships.get(1).placeShip(2, 2, false, board);
        ships.get(2).placeShip(4, 5, true, board);
        ships.get(3).placeShip(6, 0, false, board);
        ships.get(4).placeShip(8, 3, true, board);
        ships.get(5).placeShip(1, 7, false, board);
        ships.get(6).placeShip(3, 9, false, board);
        ships.get(7).placeShip(5, 1, false, board);
        ships.get(8).placeShip(7, 6, false, board);
        ships.get(9).placeShip(9, 8, false, board);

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
                    incrementSunkShips();
                    if (!areShipsLeft()) {
                        isGameOver = true;
                    }
                    return "sunk";
                }
                incrementHits();
                return "hit";
            }
        }
        incrementMisses();
        return "miss";
    }

    public boolean areShipsLeft() {
        return ships.stream().anyMatch(ship -> !ship.isSunk());
    }


    public void incrementHits() {
        hits++;
    }

    public void incrementMisses() {
        misses++;
    }

    public void incrementSunkShips() {
        sunkShips++;
    }

    public int calculateScore() {
        int score = 0;
        score += hits * 10;       // +10 points per hit
        score -= misses * 5;      // -5 points per miss
        score += sunkShips * 50;  // +50 points per sunk ship
        return score;
    }

    public Score getScore(String playerName) {
        Score score = new Score();
        score.setGameId(this.gameId);
        score.setPlayerName(playerName);
        score.setScore(calculateScore());
        score.setHits(hits);
        score.setMisses(misses);
        score.setSunkShips(sunkShips);
        return score;
    }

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

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

}