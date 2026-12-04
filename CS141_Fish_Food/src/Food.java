// Food is an entity that never moves and is always one cell in size.
public class Food extends Entity {

    // Creates a 1x1 piece of food at the given location.
    public Food(Location location) {
        super(location, 1, 1);
    }

    // Tells the world and the drawing code that this entity is Food.
    public boolean isFood() {
        return true;
    }

    // Food is shown as a star in the text printout.
    public char getSymbol() {
        return '*';
    }

    // Food does nothing on its turn.
    public void takeTurn(World world) {
        // Intentionally empty: food just sits there.
    }
}