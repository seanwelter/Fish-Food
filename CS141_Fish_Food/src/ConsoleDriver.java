// ConsoleDriver runs the model with no window: it creates the world,
// runs 20 turns, and prints the grid as text after each one.
public class ConsoleDriver {

    // Starts the text-only simulation.
    public static void main(String[] args) {
        World world = RandomFactory.createStartingWorld();
        System.out.println("Starting world:");
        System.out.println(world.toText());

        for (int turn = 1; turn <= 20; turn++) {
            world.takeTurn();
            System.out.println(world.toText());
        }
    }
}