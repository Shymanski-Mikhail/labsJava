import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Font;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class SortWindow extends JFrame {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private final SortCanvas canvas;
    private final JLabel statusLabel;

    public SortWindow(SortMethod method, SortModel model) {
        super(method.title());
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        canvas = new SortCanvas(model, method);

        statusLabel = new JLabel("Ожидание завершения потока...");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 8, 8, 8));
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel content = new JPanel(new BorderLayout());
        content.add(canvas, BorderLayout.CENTER);
        content.add(statusLabel, BorderLayout.SOUTH);
        setContentPane(content);

        setSize(440, 620);
        setLocation(60 + method.ordinal() * 450, 120);
    }

    public void refreshCanvas() {
        canvas.repaint();
    }

    public void showResult(LocalTime startTime, LocalTime endTime,
                           double pureMs, double totalMs, long delayMs) {
        statusLabel.setText(String.format(
                "<html>Начало работы потока: %s<br>"
                        + "Окончание работы потока: %s<br>"
                        + "Чистое время работы: %.1f мс<br>"
                        + "(общее %.1f мс, из них задержки %d мс)</html>",
                TIME_FORMAT.format(startTime), TIME_FORMAT.format(endTime),
                pureMs, totalMs, delayMs));
    }
}