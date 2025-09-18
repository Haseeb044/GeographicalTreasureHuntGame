
package dsa_game_project;
import java.awt.Color;

public class Location {
    private int row, col;
    private String type;
    private String symbol;
    private Color color;
    private boolean hasTreasure;
    
    public Location(int row, int col, String type, String symbol, Color color, boolean hasTreasure) {
        this.row = row;
        this.col = col;
        this.type = type;
        this.symbol = symbol;
        this.color = color;
        this.hasTreasure = hasTreasure;
    }
    
    // Getters
    public int getRow() { return row; }
    public int getCol() { return col; }
    public String getType() { return type; }
    public String getSymbol() { return symbol; }
    public Color getColor() { return color; }
    public boolean hasTreasure() { return hasTreasure; }
    
    public String getLocationKey() {
        return row + "," + col;
    }
    
    @Override
    public String toString() {
        return type + " (" + row + "," + col + ")";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Location location = (Location) obj;
        return row == location.row && col == location.col;
    }
    
    @Override
    public int hashCode() {
        return row * 31 + col;
    }
}
