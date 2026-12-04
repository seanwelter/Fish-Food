// Settings holds every number you might want to change while experimenting.
// Edit the values here, save, and run again.
public class Settings {

    // Number of columns in the grid.
    public static int GRID_WIDTH = 40;

    // Number of rows in the grid.
    public static int GRID_HEIGHT = 15;

    // How many fish are placed when the world is created.
    public static int START_FISH = 8;

    // How many food items are placed when the world is created.
    public static int START_FOOD = 8;

    // How many turns in a row a fish can go without eating before it starves
    // (and shrinks, or dies if it was already as small as it can get).
    public static int TURNS_BEFORE_STARVING = 6;

    // Chance (whole number, 0 to 100) that food appears in EACH empty cell on EACH turn.
    // For example, 1 means each empty cell has a 1% chance every turn.
    public static int FOOD_RESPAWN_PERCENT = 1;

    // Time between turns in the window, in milliseconds (smaller = faster).
    public static int TURN_DELAY_MS = 300;

    // How many pixels wide and tall each grid cell is when drawn (window only).
    public static int CELL_SIZE_PIXELS = 30;
}