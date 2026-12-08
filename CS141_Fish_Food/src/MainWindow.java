import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;

// MainWindow is the graphical version: it shows the grid and the Play/Pause and
// Reset buttons, and tells the World to take a turn each time the timer ticks.
// RUN THIS CLASS to see the animation.
public class MainWindow implements ActionListener {

	private World world;
	private GridPanel gridPanel;
	private JButton playButton;
	private JButton resetButton;
	private Timer timer;

	// Builds and shows the window.
	public MainWindow() {
		world = RandomFactory.createStartingWorld();
		gridPanel = new GridPanel(world);

		playButton = new JButton("Play");
		resetButton = new JButton("Reset");
		playButton.addActionListener(this);
		resetButton.addActionListener(this);

		timer = new Timer(Settings.TURN_DELAY_MS, this);

		JPanel buttonPanel = new JPanel();
		buttonPanel.add(playButton);
		buttonPanel.add(resetButton);

		JFrame frame = new JFrame("Fish World");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.add(gridPanel, BorderLayout.CENTER);
		frame.add(buttonPanel, BorderLayout.SOUTH);
		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}

	// Called when a button is clicked or the timer ticks.
	public void actionPerformed(ActionEvent event) {
        Object source = event.getSource();
        if (source == playButton) {
            togglePlay();
        } else if (source == resetButton) {
            reset();
        } else {
            world.takeTurn();
            gridPanel.repaint();
            if (world.isOver()) {
                finishGame();
            }
        }
	}

	// Starts the timer if it is stopped, or stops it if it is running.
	private void togglePlay() {
		if (timer.isRunning()) {
			timer.stop();
			playButton.setText("Play");
		} else {
			timer.start();
			playButton.setText("Pause");
		}
	}
	
	// Stops the animation and locks the Play button until Reset is pressed.
	private void finishGame() {
	    timer.stop();
	    playButton.setText("Play");
	    playButton.setEnabled(false);
	}

	// Stops the animation and builds a brand new starting world.
	private void reset() {
		timer.stop();
		playButton.setText("Play");
		world = RandomFactory.createStartingWorld();
		gridPanel.setWorld(world);
		playButton.setEnabled(true);
	}

	// Starts the graphical program.
	public static void main(String[] args) {
		new MainWindow();
	}
}