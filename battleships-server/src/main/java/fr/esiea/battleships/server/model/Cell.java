package fr.esiea.battleships.server.model;

public class Cell {
    private int row;
    private int column;
    private boolean isHit;
    private Ship ship;

    public Cell(int row, int column) {
        this.row = row;
        this.column = column;
        this.isHit = false;
        this.ship = null;
    }


    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getColumn() {
        return column;
    }

    public void setColumn(int column) {
        this.column = column;
    }

    public boolean isHit() {
        return isHit;
    }

    public void setHit(boolean hit) {
        isHit = hit;
    }

    public Ship getShip() {
        return ship;
    }

    public void setShip(Ship ship) {
        this.ship = ship;
    }

    
}