import java.util.Random;

// RandomFactory builds things: random locations, Food, Fish, and a whole
// starting World. It is the only class that uses Random.
public class RandomFactory {

    private static Random random = new Random();

    // Returns a random location somewhere inside a grid of the given size.
    public static Location randomLocation(int height, int width) {
        int row = random.nextInt(height);
        int col = random.nextInt(width);
        return new Location(row, col);
    }

    // Returns a random location whose cell is empty, or null if none was found.
    public static Location randomEmptyLocation(World world) {
        for (int attempt = 0; attempt < 1000; attempt++) {
            Location location = randomLocation(world.getHeight(), world.getWidth());
            if (world.isCellEmpty(location.getRow(), location.getCol())) {
                return location;
            }
        }
        return null;
    }

    // Returns true with the given percent chance (0 to 100).
    public static boolean rollPercent(int percent) {
        return random.nextInt(100) < percent;
    }

    // Builds a piece of Food at the given location.
    public static Food createFood(Location location) {
        return new Food(location);
    }

    // Builds a Fish at the given location.
    public static Fish createFish(Location location) {
        return new Fish(location);
    }

    // Builds a new world filled with the starting fish and food from Settings.
    public static World createStartingWorld() {
        World world = new World(Settings.GRID_HEIGHT, Settings.GRID_WIDTH);

        for (int i = 0; i < Settings.START_FISH; i++) {
            Location location = randomEmptyLocation(world);
            if (location == null) {
                break;
            }
            world.placeEntity(createFish(location));
        }

        for (int i = 0; i < Settings.START_FOOD; i++) {
            Location location = randomEmptyLocation(world);
            if (location == null) {
                break;
            }
            world.placeEntity(createFood(location));
        }

        return world;
    }
}