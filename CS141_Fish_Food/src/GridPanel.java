import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import javax.swing.JPanel;

// GridPanel draws whatever the World currently contains. It has no simulation rules.
public class GridPanel extends JPanel {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private World world;

    // Creates a panel that draws the given world.
    public GridPanel(World world) {
        this.world = world;
        int cell = Settings.CELL_SIZE_PIXELS;
        setPreferredSize(new Dimension(world.getWidth() * cell, world.getHeight() * cell));
    }

    // Switches to drawing a different world (used by Reset).
    public void setWorld(World world) {
        this.world = world;
        repaint();
    }

    // Draws the background, the grid lines, every entity, and the winner message.
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int cell = Settings.CELL_SIZE_PIXELS;
        int pixelWidth = world.getWidth() * cell;
        int pixelHeight = world.getHeight() * cell;

        g.setColor(new Color(220, 238, 255));
        g.fillRect(0, 0, pixelWidth, pixelHeight);

        g.setColor(new Color(190, 210, 230));
        for (int r = 0; r <= world.getHeight(); r++) {
            g.drawLine(0, r * cell, pixelWidth, r * cell);
        }
        for (int c = 0; c <= world.getWidth(); c++) {
            g.drawLine(c * cell, 0, c * cell, pixelHeight);
        }

        for (int i = 0; i < world.getEntityCount(); i++) {
            Entity entity = world.getEntity(i);
            int x = entity.getLocation().getCol() * cell;
            int y = entity.getLocation().getRow() * cell;
            int w = entity.getColCount() * cell;
            int h = entity.getRowCount() * cell;

            if (entity.isFood()) {
                g.setColor(new Color(40, 160, 60));
                g.fillOval(x + cell / 4, y + cell / 4, cell / 2, cell / 2);
            } else if (entity.isFish()) {
                g.setColor(new Color(255, 150, 40));
                g.fillRect(x + 1, y + 1, w - 2, h - 2);
                g.setColor(new Color(120, 60, 0));
                g.drawRect(x + 1, y + 1, w - 3, h - 3);
            } else {
                g.setColor(Color.GRAY);
                g.fillRect(x + 1, y + 1, w - 2, h - 2);
            }
        }

        // Drawn last so the text sits on top of the fish.
        Entity winner = world.getWinner();
        if (winner != null) {
            drawWinnerMessage(g, winner);
        }
    }

    // Draws "Best Fish Found" centered inside the given fish.
    private void drawWinnerMessage(Graphics g, Entity winner) {
        int cell = Settings.CELL_SIZE_PIXELS;
        int x = winner.getLocation().getCol() * cell;
        int y = winner.getLocation().getRow() * cell;
        int w = winner.getColCount() * cell;
        int h = winner.getRowCount() * cell;

        String message = "Best Fish Found";
        g.setFont(g.getFont().deriveFont(Font.BOLD));
        FontMetrics metrics = g.getFontMetrics();

        int textX = x + (w - metrics.stringWidth(message)) / 2;
        int textY = y + (h - metrics.getHeight()) / 2 + metrics.getAscent();

        g.setColor(Color.BLACK);
        g.drawString(message, textX, textY);
    }
}