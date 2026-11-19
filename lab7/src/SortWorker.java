import javax.swing.SwingUtilities;
import java.time.LocalTime;
import java.util.concurrent.CountDownLatch;

public class SortWorker extends Thread {
    private static final int DELAY_MS = 10;

    private final SortMethod method;
    private final SortModel model;
    private final SortWindow window;
    private final CountDownLatch startGate;
    private final int[] buffer;

    private long delayTotalMs;
    private LocalTime startTime;
    private LocalTime endTime;
    private double elapsedMs;
    private double pureMs;

    public SortWorker(SortMethod method, SortModel model, SortWindow window, CountDownLatch startGate) {
        super("sorter-" + method.name().toLowerCase());
        this.method = method;
        this.model = model;
        this.window = window;
        this.startGate = startGate;
        this.buffer = new int[model.size()];
        setDaemon(true);
    }

    @Override
    public void run() {
        try {
            startGate.await();

            startTime = LocalTime.now();
            long begin = System.nanoTime();

            if (method == SortMethod.QUICK) {
                quickSort(0, model.size() - 1);
            } else if (method == SortMethod.MERGE) {
                mergeSort(0, model.size() - 1);
            } else {
                insertionSort();
            }

            long finish = System.nanoTime();
            endTime = LocalTime.now();

            elapsedMs = (finish - begin) / 1_000_000.0;
            pureMs = Math.max(0.0, elapsedMs - delayTotalMs);

            double total = elapsedMs;
            double pure = pureMs;
            long delays = delayTotalMs;
            LocalTime start = startTime;
            LocalTime end = endTime;
            SwingUtilities.invokeLater(() -> window.showResult(start, end, pure, total, delays));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    private void step() throws InterruptedException {
        window.refreshCanvas();
        delayTotalMs += DELAY_MS;
        Thread.sleep(DELAY_MS);
    }

    private void quickSort(int low, int high) throws InterruptedException {
        if (low >= high) {
            return;
        }

        int pivot = model.get((low + high) / 2);
        int i = low;
        int j = high;

        while (i <= j) {
            while (model.get(i) < pivot) {
                i++;
            }
            while (model.get(j) > pivot) {
                j--;
            }
            if (i <= j) {
                model.swap(i, j);
                step();
                i++;
                j--;
            }
        }

        quickSort(low, j);
        quickSort(i, high);
    }

    private void mergeSort(int left, int right) throws InterruptedException {
        if (left >= right) {
            return;
        }

        int mid = (left + right) / 2;
        mergeSort(left, mid);
        mergeSort(mid + 1, right);

        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            if (model.get(i) <= model.get(j)) {
                buffer[k++] = model.get(i++);
            } else {
                buffer[k++] = model.get(j++);
            }
        }
        while (i <= mid) {
            buffer[k++] = model.get(i++);
        }
        while (j <= right) {
            buffer[k++] = model.get(j++);
        }

        for (int m = left; m <= right; m++) {
            model.write(m, buffer[m]);
            step();
        }
    }

    private void insertionSort() throws InterruptedException {
        for (int i = 1; i < model.size(); i++) {
            int key = model.get(i);
            int j = i - 1;

            while (j >= 0 && model.get(j) > key) {
                model.write(j + 1, model.get(j));
                step();
                j--;
            }

            model.write(j + 1, key);
            step();
        }
    }
}