package fr.esiea.battleships.server.model;

import java.util.ArrayList;
import java.util.List;

public class Ship {
    private String type;
    private int size;
    private List<Cell> positions;
    private boolean isSunk;

    public Ship(String type, int size) {
        this.type = type;
        this.size = size;
        this.positions = new ArrayList<>();
        this.isSunk = false;
    }

    public void placeShip(int startRow, int startCol, boolean isVertical, Board board) {
        for (int i = 0; i < size; i++) {
            int row = isVertical ? startRow + i : startRow;
            int col = isVertical ? startCol : startCol + i;
            Cell cell = board.getCell(row, col);
            cell.setShip(this);
            positions.add(cell);
        }
    }

    public boolean isAtPosition(int row, int col) {
        return positions.stream().anyMatch(cell -> cell.getRow() == row && cell.getColumn() == col);
    }

    public void hit() {
        isSunk = positions.stream().allMatch(Cell::isHit);
    }

    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public int getSize() {
        return size;
    }
    
    public void setSize(int size) {
        this.size = size;
    }
    
    public List<Cell> getPositions() {
        return positions;
    }
    
    public void setPositions(List<Cell> positions) {
        this.positions = positions;
    }
    
    public void setSunk(boolean isSunk) {
        this.isSunk = isSunk;
    }


    public boolean isSunk() {
        return isSunk;
    }
}