import java.awt.Color;

public enum SortMethod {
    QUICK("Быстрая сортировка (QuickSort)", new Color(214, 69, 65)),
    MERGE("Сортировка слиянием (MergeSort)", new Color(52, 129, 204)),
    INSERTION("Сортировка вставками (InsertionSort)", new Color(70, 170, 110));

    private final String title;
    private final Color color;

    SortMethod(String title, Color color) {
        this.title = title;
        this.color = color;
    }

    public String title() {
        return title;
    }

    public Color color() {
        return color;
    }
}