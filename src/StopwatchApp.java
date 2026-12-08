import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class StopwatchApp extends JFrame {
    private static final int UPDATE_DELAY_MS = 10;
    private static final Color DARK_BLUE = new Color(26, 44, 73);
    private static final Color ACCENT = new Color(36, 134, 89);

    private final JLabel timeLabel = new JLabel("00:00.00", SwingConstants.CENTER);
    private final JLabel statusLabel = new JLabel("Ready", SwingConstants.CENTER);
    private final JButton startPauseButton = new JButton("Start");
    private final JButton lapButton = new JButton("Lap");
    private final DefaultListModel<String> laps = new DefaultListModel<>();

    // Calls updateDisplay every 10 milliseconds while running.
    private final Timer updateTimer = new Timer(UPDATE_DELAY_MS, this::updateDisplay);

    private boolean running;
    private long startNanos;
    private long elapsedNanos;
    private int lapNumber;

    public StopwatchApp() {
        super("Stopwatch");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(440, 450));

        buildInterface();
        updateButtons();
        setLocationRelativeTo(null);
    }

    private void buildInterface() {
        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        root.setBackground(Color.WHITE);
        setContentPane(root);

        JLabel title = new JLabel("STOPWATCH", SwingConstants.CENTER);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        title.setForeground(DARK_BLUE);
        root.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(2, 1, 0, 6));
        center.setOpaque(false);

        timeLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 56));
        timeLabel.setForeground(DARK_BLUE);

        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        statusLabel.setForeground(Color.DARK_GRAY);

        center.add(timeLabel);
        center.add(statusLabel);
        root.add(center, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);

        startPauseButton.addActionListener(this::toggle);
        lapButton.addActionListener(this::recordLap);

        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(this::reset);

        buttons.add(startPauseButton);
        buttons.add(lapButton);
        buttons.add(resetButton);

        JList<String> lapList = new JList<>(laps);
        lapList.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        JScrollPane lapPane = new JScrollPane(lapList);
        lapPane.setPreferredSize(new Dimension(300, 135));
        lapPane.setBorder(BorderFactory.createTitledBorder("Laps"));

        JPanel south = new JPanel(new BorderLayout(10, 10));
        south.setOpaque(false);
        south.add(buttons, BorderLayout.NORTH);
        south.add(lapPane, BorderLayout.CENTER);

        root.add(south, BorderLayout.SOUTH);
    }

    private void toggle(ActionEvent event) {
        if (running) {
            // Pause: save the current elapsed time.
            elapsedNanos = currentElapsedNanos();
            running = false;
            updateTimer.stop();
            statusLabel.setText("Paused");
        } else {
            // Start or resume.
            startNanos = System.nanoTime() - elapsedNanos;
            running = true;
            updateTimer.start();
            statusLabel.setText("Running");
        }

        updateButtons();
        updateDisplay(null);
    }

    private void recordLap(ActionEvent event) {
        if (!running) {
            return;
        }

        lapNumber++;
        String lap = String.format(
                "Lap %02d   %s",
                lapNumber,
                formatTime(currentElapsedNanos())
        );

        laps.add(0, lap);
    }

    private void reset(ActionEvent event) {
        running = false;
        elapsedNanos = 0L;
        lapNumber = 0;

        laps.clear();
        updateTimer.stop();

        statusLabel.setText("Ready");
        updateButtons();
        updateDisplay(null);
    }

    private void updateDisplay(ActionEvent event) {
        timeLabel.setText(formatTime(currentElapsedNanos()));
    }

    private long currentElapsedNanos() {
        if (running) {
            return System.nanoTime() - startNanos;
        }

        return elapsedNanos;
    }

    private void updateButtons() {
        startPauseButton.setText(running ? "Pause" : "Start");
        startPauseButton.setForeground(
                running ? Color.RED.darker() : ACCENT.darker()
        );

        lapButton.setEnabled(running);
    }

    private static String formatTime(long nanos) {
        long centiseconds = nanos / 10_000_000L;
        long minutes = centiseconds / 6_000L;
        long seconds = (centiseconds / 100L) % 60L;
        long hundredths = centiseconds % 100L;

        return String.format("%02d:%02d.%02d",
                minutes, seconds, hundredths);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new StopwatchApp().setVisible(true)
        );
    }
}