package Custom_Component;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.text.DecimalFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JPanel;

public class RevenueChartPanel extends JPanel {
    private Map<String, Double> data = new LinkedHashMap<>();
    private final DecimalFormat formatter = new DecimalFormat("#,###");

    public RevenueChartPanel() {
        setBackground(Color.WHITE);
        // Default sample data for layout/design preview
        data.put("15/05", 10000000.0);
        data.put("16/05", 15000000.0);
        data.put("17/05", 8000000.0);
        data.put("18/05", 22000000.0);
        data.put("19/05", 12000000.0);
        data.put("20/05", 19000000.0);
        data.put("21/05", 15500000.0);
    }

    public void setData(Map<String, Double> data) {
        if (data != null && !data.isEmpty()) {
            this.data = data;
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // Padding values
        int paddingLeft = 60;
        int paddingRight = 30;
        int paddingTop = 40;
        int paddingBottom = 40;

        int chartWidth = width - paddingLeft - paddingRight;
        int chartHeight = height - paddingTop - paddingBottom;

        if (data == null || data.isEmpty()) {
            g2.setColor(new Color(150, 150, 150));
            g2.drawString("Không có dữ liệu", width / 2 - 40, height / 2);
            return;
        }

        // Find max value to normalize height
        double maxVal = 0;
        for (double val : data.values()) {
            if (val > maxVal) {
                maxVal = val;
            }
        }
        if (maxVal == 0) {
            maxVal = 1.0;
        }
        maxVal = maxVal * 1.15; // Give extra space above the bars

        // Draw horizontal grid lines and Y-axis labels
        int gridLines = 4;
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        for (int i = 0; i <= gridLines; i++) {
            double gridVal = (maxVal / gridLines) * i;
            int y = height - paddingBottom - (int) ((gridVal / maxVal) * chartHeight);
            
            // Light grid lines
            g2.setColor(new Color(240, 240, 240));
            g2.drawLine(paddingLeft, y, width - paddingRight, y);

            // Y-axis label (formatted to be short)
            g2.setColor(new Color(120, 120, 120));
            String yLabel = formatShortRevenue(gridVal);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(yLabel, paddingLeft - fm.stringWidth(yLabel) - 10, y + 4);
        }

        // Draw bars
        int numBars = data.size();
        int barGap;
        if (numBars <= 7) {
            barGap = 20;
        } else if (numBars <= 15) {
            barGap = 10;
        } else if (numBars <= 31) {
            barGap = 5;
        } else {
            barGap = 2;
        }

        int totalGaps = barGap * (numBars - 1 == 0 ? 1 : numBars - 1);
        int barWidth = (chartWidth - totalGaps) / numBars;
        if (barWidth < 3) barWidth = 3;

        int labelInterval;
        if (numBars <= 8) {
            labelInterval = 1;
        } else if (numBars <= 31) {
            labelInterval = 5;
        } else if (numBars <= 93) {
            labelInterval = 14;
        } else {
            labelInterval = 30;
        }

        // Pre-calculate which X-axis labels to draw to prevent overlap and cut-off
        java.util.List<String> keys = new java.util.ArrayList<>(data.keySet());
        boolean[] drawLabel = new boolean[numBars];
        int lastLabelX = Integer.MAX_VALUE;
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        FontMetrics fm = g2.getFontMetrics();

        if (numBars > 0) {
            drawLabel[numBars - 1] = true;
            String lbl = keys.get(numBars - 1);
            int stringWidth = fm.stringWidth(lbl);
            int x = paddingLeft + (numBars - 1) * (barWidth + barGap);
            int labelX = x + (barWidth - stringWidth) / 2;
            int maxLabelX = width - stringWidth - 5;
            if (labelX > maxLabelX) {
                labelX = maxLabelX;
            }
            lastLabelX = labelX;
        }

        for (int i = numBars - 2; i >= 0; i--) {
            if (i % labelInterval == 0) {
                String lbl = keys.get(i);
                int stringWidth = fm.stringWidth(lbl);
                int x = paddingLeft + i * (barWidth + barGap);
                int labelX = x + (barWidth - stringWidth) / 2;
                if (labelX + stringWidth < lastLabelX - 12) { // 12px min gap
                    drawLabel[i] = true;
                    lastLabelX = labelX;
                }
            }
        }

        int index = 0;
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            String label = entry.getKey();
            double val = entry.getValue();

            int x = paddingLeft + index * (barWidth + barGap);
            int barHeight = (int) ((val / maxVal) * chartHeight);
            int y = height - paddingBottom - barHeight;

            // Modern gradient fill (light orange at top, darker orange at bottom)
            GradientPaint gp = new GradientPaint(
                x, y, new Color(255, 130, 40),
                x, y + barHeight, new Color(230, 80, 0)
            );
            g2.setPaint(gp);

            // Draw bar with rounded top corners
            int roundRadius = Math.min(10, barWidth / 2);
            if (barHeight > roundRadius) {
                g2.fillRoundRect(x, y, barWidth, barHeight, roundRadius, roundRadius);
                g2.fillRect(x, y + roundRadius, barWidth, barHeight - roundRadius);
            } else {
                g2.fillRect(x, y, barWidth, barHeight);
            }

            // Draw value labels above bars (only if <= 15 bars to prevent overlap)
            if (val > 0 && numBars <= 15) {
                g2.setColor(new Color(50, 50, 50));
                g2.setFont(new Font("SansSerif", Font.BOLD, 10));
                String valStr = formatShortRevenue(val);
                int valX = x + (barWidth - fm.stringWidth(valStr)) / 2;
                g2.drawString(valStr, valX, y - 6);
            }

            // Draw X-axis label (date dd/MM)
            if (drawLabel[index]) {
                g2.setColor(new Color(80, 80, 80));
                g2.setFont(new Font("SansSerif", Font.BOLD, 10));
                int stringWidth = fm.stringWidth(label);
                int labelX = x + (barWidth - stringWidth) / 2;
                if (index == numBars - 1) {
                    int maxLabelX = width - stringWidth - 5;
                    if (labelX > maxLabelX) {
                        labelX = maxLabelX;
                    }
                }
                g2.drawString(label, labelX, height - paddingBottom + 20);
            }

            index++;
        }

        // Draw light X and Y axes
        g2.setColor(new Color(200, 200, 200));
        g2.drawLine(paddingLeft, height - paddingBottom, width - paddingRight, height - paddingBottom);
        g2.drawLine(paddingLeft, paddingTop, paddingLeft, height - paddingBottom);
    }

    private String formatShortRevenue(double val) {
        if (val >= 1000000000.0) {
            return String.format("%.1f Tỷ", val / 1000000000.0);
        } else if (val >= 1000000.0) {
            return String.format("%.1f Tr", val / 1000000.0);
        } else if (val >= 1000.0) {
            return String.format("%.0f K", val / 1000.0);
        } else {
            return formatter.format(val);
        }
    }
}
