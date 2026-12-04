// A Fish moves one cell per turn toward the nearest thing it can eat.
// It grows when it eats and shrinks (or dies) when it starves.
public class Fish extends Entity {

    private int turnsSinceEating;

    // Creates a 1x1 fish at the given location that has just "eaten".
    public Fish(Location location) {
        super(location, 1, 1);
        this.turnsSinceEating = 0;
    }

    // Tells the world and the drawing code that this entity is a Fish.
    public boolean isFish() {
        return true;
    }

    // A fish can eat Food, and any Fish that is smaller than itself.
    public boolean canEat(Entity other) {
        if (other == null) {
            return false;
        }
        if (other == this) {
            return false;
        }
        if (other.isFood()) {
            return true;
        }
        if (other.isFish() && other.getArea() < this.getArea()) {
            return true;
        }
        return false;
    }

    // A fish is shown as a digit equal to its area (1 to 9), or # if bigger than 9.
    public char getSymbol() {
        int area = getArea();
        if (area > 9) {
            return '#';
        }
        String digits = "0123456789";
        return digits.charAt(area);
    }

    // One turn: move toward the nearest food, eat and grow if possible,
    // otherwise count a hungry turn and maybe starve.
    public void takeTurn(World world) {
        Entity target = world.findNearestTarget(this);
        int eaten = 0;
        if (target != null) {
            eaten = world.stepToward(this, target);
        }

        if (eaten > 0) {
            turnsSinceEating = 0;
            for (int i = 0; i < eaten; i++) {
                grow(world);
            }
            return;
        }

        turnsSinceEating = turnsSinceEating + 1;
        if (turnsSinceEating >= Settings.TURNS_BEFORE_STARVING) {
            starve(world);
        }
    }

    // Makes the fish one step bigger: it alternates adding a column, then a row
    // (1x1, 1x2, 2x2, 2x3, ...). If there is no room, it does not grow.
    private void grow(World world) {
        int rows = getRowCount();
        int cols = getColCount();
        int newRows = rows;
        int newCols = cols;
        if (rows == cols) {
            newCols = cols + 1;
        } else {
            newRows = rows + 1;
        }

        int row = getLocation().getRow();
        int col = getLocation().getCol();

        // First try growing toward the right / downward.
        if (world.isAreaFree(row, col, newRows, newCols, this)) {
            world.reshapeEntity(this, row, col, newRows, newCols);
            return;
        }

        // Otherwise try growing toward the left / upward.
        int shiftedRow = row - (newRows - rows);
        int shiftedCol = col - (newCols - cols);
        if (world.isAreaFree(shiftedRow, shiftedCol, newRows, newCols, this)) {
            world.reshapeEntity(this, shiftedRow, shiftedCol, newRows, newCols);
        }
    }

    // Shrinks the fish by one row and one column, or removes it if that
    // would leave it with 0 rows or 0 columns.
    private void starve(World world) {
        turnsSinceEating = 0;
        int newRows = getRowCount() - 1;
        int newCols = getColCount() - 1;
        if (newRows < 1 || newCols < 1) {
            world.removeEntity(this);
            return;
        }
        int row = getLocation().getRow();
        int col = getLocation().getCol();
        world.reshapeEntity(this, row, col, newRows, newCols);
    }
}