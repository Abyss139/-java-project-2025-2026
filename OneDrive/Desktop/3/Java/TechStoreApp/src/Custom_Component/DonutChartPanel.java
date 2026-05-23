package Custom_Component;

import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;

/**
 * Biểu đồ Donut (vòng tròn rỗng) hiển thị tỷ trọng doanh thu theo danh mục.
 * Vẽ thuần bằng Java2D.
 */
public class DonutChartPanel extends JPanel {

    private Map<String, Double> data;

    // Bảng màu cố định (lên đến 8 danh mục)
    private static final Color[] PALETTE = {
        new Color(99,  102, 241), // Indigo
        new Color(20,  184, 166), // Teal
        new Color(249, 115, 22),  // Orange
        new Color(239, 68,  68),  // Red
        new Color(34,  197, 94),  // Green
        new Color(168, 85,  247), // Purple
        new Color(234, 179, 8),   // Yellow
        new Color(59,  130, 246), // Blue
    };

    private static final Font LEGEND_FONT  = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font EMPTY_FONT   = new Font("Segoe UI", Font.ITALIC, 13);
    private static final Color LABEL_COLOR = new Color(107, 114, 128);

    public DonutChartPanel() {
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

        List<String> keys = new ArrayList<>(data.keySet());
        List<Double> vals = new ArrayList<>(data.values());
        double total = vals.stream().mapToDouble(d -> d).sum();
        if (total == 0) { drawEmpty(g); return; }

        int w = getWidth();
        int h = getHeight();
        int legendWidth = 140;
        int diameter = Math.min(w - legendWidth - 20, h - 20);
        if (diameter < 40) { drawEmpty(g); return; }

        int x0 = (w - legendWidth - diameter) / 2;
        int y0 = (h - diameter) / 2;
        int thickness = diameter / 4; // Độ dày vành donut

        // Vẽ từng cung
        double startAngle = -90.0;
        for (int i = 0; i < keys.size(); i++) {
            double fraction = vals.get(i) / total;
            double sweepAngle = fraction * 360.0;
            Color c = PALETTE[i % PALETTE.length];

            // Cung ngoài
            g2.setColor(c);
            g2.fill(new Arc2D.Double(x0, y0, diameter, diameter, startAngle, sweepAngle, Arc2D.PIE));

            startAngle += sweepAngle;
        }

        // Vẽ hình tròn trắng ở giữa để tạo hiệu ứng donut
        int innerDiam = diameter - thickness * 2;
        int innerX = x0 + thickness;
        int innerY = y0 + thickness;
        g2.setColor(getBackground() != null && isOpaque() ? getBackground() : Color.WHITE);
        g2.fillOval(innerX, innerY, innerDiam, innerDiam);

        // Vẽ text tổng ở giữa donut
        g2.setColor(new Color(17, 24, 39));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        String centerLabel = "TỔNG";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(centerLabel, x0 + diameter / 2 - fm.stringWidth(centerLabel) / 2, y0 + diameter / 2 - 4);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        String totalLabel = formatShort(total);
        fm = g2.getFontMetrics();
        g2.setColor(PALETTE[0]);
        g2.drawString(totalLabel, x0 + diameter / 2 - fm.stringWidth(totalLabel) / 2, y0 + diameter / 2 + 12);

        // Vẽ Legend bên phải
        int legendX = x0 + diameter + 20;
        int legendY = y0 + 10;
        g2.setFont(LEGEND_FONT);
        for (int i = 0; i < keys.size(); i++) {
            Color c = PALETTE[i % PALETTE.length];
            double pct = vals.get(i) / total * 100;

            // Ô màu
            g2.setColor(c);
            g2.fillRoundRect(legendX, legendY, 12, 12, 4, 4);

            // Tên danh mục
            g2.setColor(new Color(55, 65, 81));
            String name = keys.get(i);
            FontMetrics fmLocal = g2.getFontMetrics(LEGEND_FONT);
            int maxTextWidth = w - legendX - 25;
            if (fmLocal.stringWidth(name) > maxTextWidth) {
                while (name.length() > 3 && fmLocal.stringWidth(name + "…") > maxTextWidth) {
                    name = name.substring(0, name.length() - 1);
                }
                name = name + "…";
            }
            g2.drawString(name, legendX + 18, legendY + 11);

            // Phần trăm
            g2.setColor(LABEL_COLOR);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            String pctStr = String.format("%.1f%%", pct);
            g2.drawString(pctStr, legendX + 18, legendY + 24);
            g2.setFont(LEGEND_FONT);

            legendY += 40;
            if (legendY > h - 30) break;
        }
    }

    private void drawEmpty(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(LABEL_COLOR);
        g2.setFont(EMPTY_FONT);
        String msg = "Không có dữ liệu";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
    }

    private String unit = "VNĐ";

    public void setUnit(String unit) {
        this.unit = unit;
    }

    private String formatShort(double val) {
        if ("VNĐ".equals(unit)) {
            if (val >= 1_000_000_000) return String.format("%.1fB VNĐ", val / 1_000_000_000);
            if (val >= 1_000_000)     return String.format("%.0fM VNĐ", val / 1_000_000);
            if (val >= 1_000)         return String.format("%.0fK VNĐ", val / 1_000);
            return String.format("%.0f VNĐ", val);
        } else {
            return String.format("%,.0f %s", val, unit);
        }
    }
}
