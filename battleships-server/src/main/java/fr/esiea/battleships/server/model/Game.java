package fr.esiea.battleships.server.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "games")
public class Game {
    @Id
    private String gameId;

    @Transient // Marks this field as non-persistent
    private Board board;

    @Transient // Marks this field as non-persistent
    private List<Ship> ships;

    private boolean isGameOver;


    public Game() {
        this.board = new Board();
        this.ships = new ArrayList<>();
        this.isGameOver = false;
    }

    public Game(String gameId) {
        this();
        this.gameId = gameId;
        this.ships = initializeShips();
    }

    private List<Ship> initializeShips() {
        List<Ship> ships = new ArrayList<>();
        ships.add(new Ship("Aircraft Carrier", 4));
        ships.add(new Ship("Cruiser", 3));
        ships.add(new Ship("Destroyer", 2));
        ships.add(new Ship("Torpedo Boat", 1));
        return ships;
    }

    // Place ships on the board
    public void placeShips() {
        ships.get(0).placeShip(0, 0, true, board); // Aircraft Carrier (vertical)
        ships.get(1).placeShip(2, 2, false, board); // Cruiser (horizontal)
        ships.get(2).placeShip(4, 4, true, board); // Destroyer (vertical)
        ships.get(3).placeShip(6, 6, false, board); // Torpedo Boat (horizontal)
    }

    // Fire at a target on the board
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

    // Check if any ships are left
    public boolean areShipsLeft() {
        return ships.stream().anyMatch(ship -> !ship.isSunk());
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
}