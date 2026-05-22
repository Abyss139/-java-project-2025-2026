package Custom_Component;

import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;

/**
 * Biểu đồ đường (Line Chart) cho doanh thu theo ngày.
 * Vẽ thuần bằng Java2D - không cần thư viện ngoài.
 */
public class SalesTrendChart extends JPanel {

    private Map<String, Double> data;

    // Màu sắc chủ đạo
    private static final Color LINE_COLOR    = new Color(99, 102, 241);  // Indigo-500
    private static final Color FILL_TOP      = new Color(99, 102, 241, 60);
    private static final Color FILL_BOTTOM   = new Color(99, 102, 241, 0);
    private static final Color GRID_COLOR    = new Color(229, 231, 235);
    private static final Color LABEL_COLOR   = new Color(107, 114, 128); // Gray-500
    private static final Color DOT_COLOR     = new Color(99, 102, 241);
    private static final Color DOT_BORDER    = Color.WHITE;
    private static final Color ZERO_LINE     = new Color(209, 213, 219);
    private static final Font  LABEL_FONT    = new Font("Segoe UI", Font.PLAIN, 11);

    private static final int PADDING_LEFT    = 65;
    private static final int PADDING_RIGHT   = 20;
    private static final int PADDING_TOP     = 20;
    private static final int PADDING_BOTTOM  = 40;

    public SalesTrendChart() {
        setOpaque(false);
    }

    public void setData(Map<String, Double> data) {
        this.data = data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (data == null || data.isEmpty()) {
            drawEmpty(g);
            return;
        }

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int chartW = w - PADDING_LEFT - PADDING_RIGHT;
        int chartH = h - PADDING_TOP - PADDING_BOTTOM;

        List<String> labels = new ArrayList<>(data.keySet());
        List<Double> values = new ArrayList<>(data.values());
        int n = labels.size();

        double maxVal = values.stream().mapToDouble(d -> d).max().orElse(1.0);
        if (maxVal == 0) maxVal = 1.0;

        // Vẽ lưới ngang (5 mức)
        g2.setStroke(new BasicStroke(1f));
        int gridLines = 4;
        for (int i = 0; i <= gridLines; i++) {
            int y = PADDING_TOP + (int)(chartH * i / gridLines);
            g2.setColor(GRID_COLOR);
            g2.drawLine(PADDING_LEFT, y, PADDING_LEFT + chartW, y);

            // Nhãn trục Y (giá trị tiền)
            double yVal = maxVal * (gridLines - i) / gridLines;
            g2.setColor(LABEL_COLOR);
            g2.setFont(LABEL_FONT);
            String yLabel = formatMoney(yVal);
            g2.drawString(yLabel, PADDING_LEFT - g2.getFontMetrics().stringWidth(yLabel) - 6, y + 4);
        }

        // Tính tọa độ các điểm
        float stepX = (float) chartW / (n - 1 == 0 ? 1 : n - 1);
        int[] xs = new int[n];
        int[] ys = new int[n];
        for (int i = 0; i < n; i++) {
            xs[i] = PADDING_LEFT + (int)(i * stepX);
            ys[i] = PADDING_TOP + chartH - (int)(values.get(i) / maxVal * chartH);
        }

        // Vẽ vùng tô màu (gradient fill dưới đường)
        Path2D fillPath = new Path2D.Float();
        fillPath.moveTo(xs[0], PADDING_TOP + chartH);
        fillPath.lineTo(xs[0], ys[0]);
        for (int i = 1; i < n; i++) {
            // Cubic bezier để đường mượt hơn
            float cpX = (xs[i - 1] + xs[i]) / 2f;
            fillPath.curveTo(cpX, ys[i - 1], cpX, ys[i], xs[i], ys[i]);
        }
        fillPath.lineTo(xs[n - 1], PADDING_TOP + chartH);
        fillPath.closePath();

        GradientPaint gp = new GradientPaint(
            0, PADDING_TOP, FILL_TOP,
            0, PADDING_TOP + chartH, FILL_BOTTOM
        );
        g2.setPaint(gp);
        g2.fill(fillPath);

        // Vẽ đường chính
        Path2D linePath = new Path2D.Float();
        linePath.moveTo(xs[0], ys[0]);
        for (int i = 1; i < n; i++) {
            float cpX = (xs[i - 1] + xs[i]) / 2f;
            linePath.curveTo(cpX, ys[i - 1], cpX, ys[i], xs[i], ys[i]);
        }
        g2.setColor(LINE_COLOR);
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(linePath);

        // Pre-calculate which X-axis labels to draw to prevent overlap and cut-off
        boolean drawDots = (n <= 30);
        int labelInterval;
        if (n <= 8) {
            labelInterval = 1;
        } else if (n <= 31) {
            labelInterval = 5;
        } else if (n <= 93) {
            labelInterval = 14;
        } else {
            labelInterval = 30;
        }

        boolean[] drawLabel = new boolean[n];
        int lastLabelX = Integer.MAX_VALUE;
        g2.setFont(LABEL_FONT);
        FontMetrics fm = g2.getFontMetrics();

        if (n > 0) {
            drawLabel[n - 1] = true;
            String lbl = labels.get(n - 1);
            int stringWidth = fm.stringWidth(lbl);
            int labelX = xs[n - 1] - stringWidth / 2;
            int maxLabelX = w - stringWidth - 5;
            if (labelX > maxLabelX) {
                labelX = maxLabelX;
            }
            lastLabelX = labelX;
        }

        for (int i = n - 2; i >= 0; i--) {
            if (i % labelInterval == 0) {
                String lbl = labels.get(i);
                int stringWidth = fm.stringWidth(lbl);
                int labelX = xs[i] - stringWidth / 2;
                if (labelX + stringWidth < lastLabelX - 12) { // 12px min gap
                    drawLabel[i] = true;
                    lastLabelX = labelX;
                }
            }
        }

        // Vẽ các điểm và nhãn trục X
        for (int i = 0; i < n; i++) {
            // Điểm tròn
            if (drawDots) {
                g2.setColor(DOT_BORDER);
                g2.fillOval(xs[i] - 5, ys[i] - 5, 10, 10);
                g2.setColor(DOT_COLOR);
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(xs[i] - 5, ys[i] - 5, 10, 10);
            }

            // Nhãn X
            if (drawLabel[i]) {
                g2.setColor(LABEL_COLOR);
                String lbl = labels.get(i);
                int lw = fm.stringWidth(lbl);
                int labelX = xs[i] - lw / 2;
                if (i == n - 1) {
                    int maxLabelX = w - lw - 5;
                    if (labelX > maxLabelX) {
                        labelX = maxLabelX;
                    }
                }
                g2.drawString(lbl, labelX, h - PADDING_BOTTOM + 16);
            }
        }
    }

    private void drawEmpty(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(LABEL_COLOR);
        g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        String msg = "Không có dữ liệu";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
    }

    private String formatMoney(double val) {
        if (val >= 1_000_000_000) return String.format("%.1fB", val / 1_000_000_000);
        if (val >= 1_000_000)     return String.format("%.0fM", val / 1_000_000);
        if (val >= 1_000)         return String.format("%.0fK", val / 1_000);
        return String.format("%.0f", val);
    }
}
