// A Location is a spot on the grid: a row number and a column number.
public class Location {

    private int row;
    private int col;

    // Creates a location with the given row and column.
    public Location(int row, int col) {
        this.row = row;
        this.col = col;
    }

    // Returns the row number.
    public int getRow() {
        return row;
    }

    // Returns the column number.
    public int getCol() {
        return col;
    }
}