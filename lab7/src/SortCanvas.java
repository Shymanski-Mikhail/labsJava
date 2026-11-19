import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class SortCanvas extends JPanel {
    private static final int TOP_INSET = 42;
    private static final int BOTTOM_INSET = 10;

    private final SortModel model;
    private final SortMethod method;

    public SortCanvas(SortModel model, SortMethod method) {
        this.model = model;
        this.method = method;
        setBackground(new Color(250, 250, 250));
        setPreferredSize(new Dimension(420, 480));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(new Color(40, 40, 40));
        g.drawString(method.title(), 10, 26);

        int[] values = model.snapshot();
        int plotTop = TOP_INSET;
        int plotBottom = getHeight() - BOTTOM_INSET;
        int plotHeight = plotBottom - plotTop;
        if (plotHeight < 10) {
            plotHeight = 10;
        }

        int barWidth = values.length > 0 ? getWidth() / values.length : getWidth();
        if (barWidth < 1) {
            barWidth = 1;
        }

        g.setColor(method.color());
        for (int i = 0; i < values.length; i++) {
            int barHeight = values[i] * plotHeight / model.maxValue();
            if (barHeight < 2) {
                barHeight = 2;
            }
            int x = i * barWidth + 1;
            int width = barWidth - 2;
            if (width < 1) {
                width = 1;
            }
            g.fillRect(x, plotBottom - barHeight, width, barHeight);
        }
    }
}