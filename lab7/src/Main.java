import javax.swing.SwingUtilities;
import java.util.Random;
import java.util.concurrent.CountDownLatch;

public class Main {
    private static final int DATA_COUNT = 60;
    private static final int MAX_VALUE = 300;

    public static void main(String[] args) {
        int[] source = new int[DATA_COUNT];
        Random random = new Random(12345);
        for (int i = 0; i < DATA_COUNT; i++) {
            source[i] = 1 + random.nextInt(MAX_VALUE);
        }

        CountDownLatch startGate = new CountDownLatch(1);
        SortMethod[] methods = SortMethod.values();
        SortWindow[] windows = new SortWindow[methods.length];
        SortWorker[] workers = new SortWorker[methods.length];

        for (int i = 0; i < methods.length; i++) {
            SortModel model = new SortModel(source);
            windows[i] = new SortWindow(methods[i], model);
            workers[i] = new SortWorker(methods[i], model, windows[i], startGate);
        }

        for (SortWorker worker : workers) {
            worker.start();
        }

        SwingUtilities.invokeLater(() -> {
            for (SortWindow window : windows) {
                window.setVisible(true);
            }
            startGate.countDown();
        });
    }
}