// Entity is the abstract parent of everything that can live in the world.
// Every entity has a location (its top-left cell), a size in rows and columns,
// and a flag saying whether it is still alive.
public abstract class Entity {

    private Location location;
    private int rowCount;
    private int colCount;
    private boolean alive;

    // Creates an entity with a top-left location and a size. It starts out alive.
    public Entity(Location location, int rowCount, int colCount) {
        this.location = location;
        this.rowCount = rowCount;
        this.colCount = colCount;
        this.alive = true;
    }

    // Returns the top-left location of this entity.
    public Location getLocation() {
        return location;
    }

    // Changes the top-left location of this entity.
    public void setLocation(Location location) {
        this.location = location;
    }

    // Returns how many rows tall this entity is.
    public int getRowCount() {
        return rowCount;
    }

    // Returns how many columns wide this entity is.
    public int getColCount() {
        return colCount;
    }

    // Changes the size of this entity.
    public void setSize(int rowCount, int colCount) {
        this.rowCount = rowCount;
        this.colCount = colCount;
    }

    // Returns the number of cells this entity covers.
    public int getArea() {
        return rowCount * colCount;
    }

    // Returns true if this entity is still in the world.
    public boolean isAlive() {
        return alive;
    }

    // Marks this entity as dead (the World calls this when it removes the entity).
    public void markDead() {
        alive = false;
    }

    // Returns true if this entity is Food. Food overrides this.
    public boolean isFood() {
        return false;
    }

    // Returns true if this entity is a Fish. Fish overrides this.
    public boolean isFish() {
        return false;
    }

    // Returns true if this entity is able to eat the other one.
    // By default nothing eats anything; children override this.
    public boolean canEat(Entity other) {
        return false;
    }

    // Returns the character used to show this entity in the text printout.
    public abstract char getSymbol();

    // Lets this entity do whatever it does during one turn.
    public abstract void takeTurn(World world);
}