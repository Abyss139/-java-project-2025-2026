package View.User;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JLabel;

/**
 * Custom JLabel subclass designed specifically for the sidebar logo header.
 * It renders a beautiful, rounded orange-to-coral gradient background card
 * to make the SMARTHUB brand stand out premiumly.
 */
public class LogoLabel extends JLabel {
    public LogoLabel() {
        setOpaque(false);
        setForeground(Color.WHITE);
        setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 22));
        setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
    }

    @Override
    public Color getForeground() {
        return Color.WHITE;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Draw rounded gradient background card
        GradientPaint gp = new GradientPaint(
            0, 0, new Color(255, 126, 0),
            w, 0, new Color(255, 75, 43)
        );
        g2.setPaint(gp);
        g2.fillRoundRect(0, 0, w, h, 14, 14);

        g2.dispose();
        super.paintComponent(g);
    }
}
