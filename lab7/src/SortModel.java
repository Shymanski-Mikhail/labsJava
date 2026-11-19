public class SortModel {
    private final int[] data;
    private final int maxValue;

    public SortModel(int[] source) {
        this.data = source.clone();
        int max = 0;
        for (int value : data) {
            if (value > max) {
                max = value;
            }
        }
        this.maxValue = max;
    }

    public synchronized void swap(int i, int j) {
        int tmp = data[i];
        data[i] = data[j];
        data[j] = tmp;
    }

    public synchronized void write(int index, int value) {
        data[index] = value;
    }

    public synchronized int get(int index) {
        return data[index];
    }

    public synchronized int[] snapshot() {
        return data.clone();
    }

    public int size() {
        return data.length;
    }

    public int maxValue() {
        return maxValue;
    }
}