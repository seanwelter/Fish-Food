import java.util.ArrayList;

// World is the grid plus the list of everything living in it.
// It knows the rules for placing, moving, eating, resizing and removing entities,
// and it runs one turn at a time. It knows nothing about windows or drawing.
public class World {

    private int height;
    private int width;
    private Entity[][] grid;
    private ArrayList<Entity> entities;
    private int turnNumber;

    // Creates an empty world with the given number of rows (height) and columns (width).
    public World(int height, int width) {
        this.height = height;
        this.width = width;
        this.grid = new Entity[height][width];
        this.entities = new ArrayList<Entity>();
        this.turnNumber = 0;
    }

    // ---------- simple getters ----------

    // Returns the number of rows in the grid.
    public int getHeight() {
        return height;
    }

    // Returns the number of columns in the grid.
    public int getWidth() {
        return width;
    }

    // Returns how many turns have been taken so far.
    public int getTurnNumber() {
        return turnNumber;
    }

    // Returns how many entities are in the world.
    public int getEntityCount() {
        return entities.size();
    }

    // Returns the entity at position i of the entity list.
    public Entity getEntity(int i) {
        return entities.get(i);
    }

    // Returns true if the row and column are inside the grid.
    public boolean isInside(int row, int col) {
        return row >= 0 && row < height && col >= 0 && col < width;
    }

    // Returns true if the cell is inside the grid and holds nothing.
    public boolean isCellEmpty(int row, int col) {
        if (!isInside(row, col)) {
            return false;
        }
        return grid[row][col] == null;
    }

    // Returns how many fish are alive.
    public int countFish() {
        int count = 0;
        for (int i = 0; i < entities.size(); i++) {
            if (entities.get(i).isFish()) {
                count++;
            }
        }
        return count;
    }

    // Returns how many food items exist.
    public int countFood() {
        int count = 0;
        for (int i = 0; i < entities.size(); i++) {
            if (entities.get(i).isFood()) {
                count++;
            }
        }
        return count;
    }

    // ---------- placing, resizing and removing ----------

    // Returns true if every cell of the rectangle is inside the grid and is
    // either empty or already occupied by "self".
    public boolean isAreaFree(int row, int col, int rowCount, int colCount, Entity self) {
        for (int r = row; r < row + rowCount; r++) {
            for (int c = col; c < col + colCount; c++) {
                if (!isInside(r, c)) {
                    return false;
                }
                Entity occupant = grid[r][c];
                if (occupant != null && occupant != self) {
                    return false;
                }
            }
        }
        return true;
    }

    // Adds an entity to the world at its own location. Returns false if there is no room.
    public boolean placeEntity(Entity entity) {
        Location location = entity.getLocation();
        if (!isAreaFree(location.getRow(), location.getCol(),
                entity.getRowCount(), entity.getColCount(), entity)) {
            return false;
        }
        fillCells(entity);
        entities.add(entity);
        return true;
    }

    // Takes an entity out of the world completely (used when it is eaten or dies).
    public void removeEntity(Entity entity) {
        if (entity == null) {
            return;
        }
        clearCells(entity);
        entity.markDead();
        entities.remove(entity);
    }

    // Gives an entity a new top-left location and size. The caller must already
    // have checked that the new area is free.
    public void reshapeEntity(Entity entity, int newRow, int newCol, int newRows, int newCols) {
        clearCells(entity);
        entity.setLocation(new Location(newRow, newCol));
        entity.setSize(newRows, newCols);
        fillCells(entity);
    }

    // Writes the entity into every grid cell it covers.
    private void fillCells(Entity entity) {
        Location location = entity.getLocation();
        for (int r = location.getRow(); r < location.getRow() + entity.getRowCount(); r++) {
            for (int c = location.getCol(); c < location.getCol() + entity.getColCount(); c++) {
                if (isInside(r, c)) {
                    grid[r][c] = entity;
                }
            }
        }
    }

    // Sets to null every grid cell that currently holds this entity.
    private void clearCells(Entity entity) {
        Location location = entity.getLocation();
        for (int r = location.getRow(); r < location.getRow() + entity.getRowCount(); r++) {
            for (int c = location.getCol(); c < location.getCol() + entity.getColCount(); c++) {
                if (isInside(r, c) && grid[r][c] == entity) {
                    grid[r][c] = null;
                }
            }
        }
    }

    // ---------- hunting and moving ----------

    // Finds the closest entity that the hunter is able to eat. Returns null if none.
    public Entity findNearestTarget(Entity hunter) {
        Entity best = null;
        int bestDistance = 0;
        for (int i = 0; i < entities.size(); i++) {
            Entity other = entities.get(i);
            if (hunter.canEat(other)) {
                int distance = distanceBetween(hunter, other);
                if (best == null || distance < bestDistance) {
                    best = other;
                    bestDistance = distance;
                }
            }
        }
        return best;
    }

    // Moves the hunter one cell toward the target (up, down, left or right).
    // Returns how many things it ate on the way (0 if it ate nothing or could not move).
    public int stepToward(Entity hunter, Entity target) {
        int rowGap = rowGapBetween(hunter, target);
        int colGap = colGapBetween(hunter, target);
        int rowStep = sign(rowGap);
        int colStep = sign(colGap);

        int result = -1;
        if (absolute(rowGap) >= absolute(colGap)) {
            // The vertical gap is bigger, so try up/down first, then left/right.
            if (rowStep != 0) {
                result = tryStep(hunter, rowStep, 0);
            }
            if (result < 0 && colStep != 0) {
                result = tryStep(hunter, 0, colStep);
            }
        } else {
            // The horizontal gap is bigger, so try left/right first, then up/down.
            if (colStep != 0) {
                result = tryStep(hunter, 0, colStep);
            }
            if (result < 0 && rowStep != 0) {
                result = tryStep(hunter, rowStep, 0);
            }
        }

        if (result < 0) {
            return 0;
        }
        return result;
    }

    // Tries to move the mover by the given step. Returns -1 if it is blocked,
    // otherwise the number of things eaten.
    private int tryStep(Entity mover, int rowStep, int colStep) {
        int newRow = mover.getLocation().getRow() + rowStep;
        int newCol = mover.getLocation().getCol() + colStep;
        if (!canMoveTo(mover, newRow, newCol)) {
            return -1;
        }
        return moveEntity(mover, newRow, newCol);
    }

    // Returns true if the mover, placed with its top-left at (row, col), would stay inside
    // the grid and would only overlap empty cells, itself, or things it can eat.
    private boolean canMoveTo(Entity mover, int row, int col) {
        for (int r = row; r < row + mover.getRowCount(); r++) {
            for (int c = col; c < col + mover.getColCount(); c++) {
                if (!isInside(r, c)) {
                    return false;
                }
                Entity occupant = grid[r][c];
                if (occupant != null && occupant != mover && !mover.canEat(occupant)) {
                    return false;
                }
            }
        }
        return true;
    }

    // Moves the entity so its top-left is at (newRow, newCol), eating whatever
    // is in the way. Returns how many things were eaten.
    private int moveEntity(Entity entity, int newRow, int newCol) {
        clearCells(entity);
        int eaten = 0;
        for (int r = newRow; r < newRow + entity.getRowCount(); r++) {
            for (int c = newCol; c < newCol + entity.getColCount(); c++) {
                Entity occupant = grid[r][c];
                if (occupant != null) {
                    removeEntity(occupant);
                    eaten++;
                }
            }
        }
        entity.setLocation(new Location(newRow, newCol));
        fillCells(entity);
        return eaten;
    }

    // ---------- distance helpers ----------

    // Returns the signed gap between two ranges on one axis:
    // 0 if they overlap, negative if b is before a, positive if b is after a.
    private int signedGap(int aStart, int aSize, int bStart, int bSize) {
        int aEnd = aStart + aSize - 1;
        int bEnd = bStart + bSize - 1;
        if (bEnd < aStart) {
            return bEnd - aStart;
        }
        if (bStart > aEnd) {
            return bStart - aEnd;
        }
        return 0;
    }

    // Returns the signed vertical gap from one entity to another.
    private int rowGapBetween(Entity from, Entity to) {
        return signedGap(from.getLocation().getRow(), from.getRowCount(),
                to.getLocation().getRow(), to.getRowCount());
    }

    // Returns the signed horizontal gap from one entity to another.
    private int colGapBetween(Entity from, Entity to) {
        return signedGap(from.getLocation().getCol(), from.getColCount(),
                to.getLocation().getCol(), to.getColCount());
    }

    // Returns the number of steps (up/down/left/right) between two entities.
    private int distanceBetween(Entity a, Entity b) {
        return absolute(rowGapBetween(a, b)) + absolute(colGapBetween(a, b));
    }

    // Returns the number without its minus sign.
    private int absolute(int number) {
        if (number < 0) {
            return -number;
        }
        return number;
    }

    // Returns 1 for positive numbers, -1 for negative numbers, and 0 for zero.
    private int sign(int number) {
        if (number > 0) {
            return 1;
        }
        if (number < 0) {
            return -1;
        }
        return 0;
    }

    // ---------- turns and respawning ----------

    // Runs one turn: every entity acts once, then new food may appear.
    public void takeTurn() {
        turnNumber = turnNumber + 1;

        // Copy the list first, because entities can be removed while we loop.
        Entity[] snapshot = new Entity[entities.size()];
        for (int i = 0; i < entities.size(); i++) {
            snapshot[i] = entities.get(i);
        }

        for (int i = 0; i < snapshot.length; i++) {
            Entity entity = snapshot[i];
            if (entity != null && entity.isAlive()) {
                entity.takeTurn(this);
            }
        }

        respawnFood();
    }

    // Gives every empty cell a chance (Settings.FOOD_RESPAWN_PERCENT) to grow new food.
    private void respawnFood() {
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                if (grid[r][c] == null && RandomFactory.rollPercent(Settings.FOOD_RESPAWN_PERCENT)) {
                    placeEntity(RandomFactory.createFood(new Location(r, c)));
                }
            }
        }
    }

    // ---------- text output ----------

    // Returns the whole grid as text, with a status line on top.
    public String toText() {
        String text = "Turn " + turnNumber + " | Fish: " + countFish()
                + " | Food: " + countFood() + "\n";
        for (int r = 0; r < height; r++) {
            String line = "";
            for (int c = 0; c < width; c++) {
                Entity entity = grid[r][c];
                if (entity == null) {
                    line = line + ".";
                } else {
                    line = line + entity.getSymbol();
                }
            }
            text = text + line + "\n";
        }
        return text;
    }
}