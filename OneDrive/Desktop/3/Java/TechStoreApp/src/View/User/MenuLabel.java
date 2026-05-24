package View.User;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

/**
 * Custom JLabel subclass designed specifically for the sidebar admin menu.
 * It renders a smooth orange-to-coral gradient pill background when selected,
 * a light orange background on hover, and dynamically tints its white source icons
 * to slate/gray (normal) or brand orange (hover) for perfect contrast on a white sidebar.
 */
public class MenuLabel extends JLabel {
    private boolean selected = false;
    private boolean hovered = false;

    private Icon originalIcon;
    private Icon normalIcon;
    private Icon hoveredIcon;
    private Icon selectedIcon;

    public MenuLabel() {
        // Enforce padding border: Top: 6, Left: 30, Bottom: 6, Right: 20
        setBorder(BorderFactory.createEmptyBorder(6, 30, 6, 20));
        // Use a nice readable Slate-600 color for unselected text
        setForeground(new Color(51, 65, 85));
    }

    @Override
    public boolean isOpaque() {
        // Return false so that standard Swing background painting is bypassed.
        // We handle background drawing manually in paintComponent.
        return false;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        if (selected) {
            setForeground(Color.WHITE);
        } else {
            this.hovered = false; // Clear hover state when deselecting
            setForeground(new Color(51, 65, 85));
        }
        updateIconState();
        repaint();
    }

    public boolean isHovered() {
        return hovered;
    }

    public void setHovered(boolean hovered) {
        this.hovered = hovered;
        if (!selected) {
            if (hovered) {
                setForeground(new Color(255, 102, 0)); // Brand Orange
            } else {
                setForeground(new Color(51, 65, 85)); // Slate 600
            }
        }
        updateIconState();
        repaint();
    }

    @Override
    public void setIcon(Icon icon) {
        if (icon instanceof ImageIcon && icon != normalIcon && icon != hoveredIcon && icon != selectedIcon) {
            this.originalIcon = icon;
            // Generate color-tinted versions of the original white/light icon
            this.normalIcon = tintIcon((ImageIcon) icon, new Color(100, 116, 139)); // Slate-400 for visible normal state
            this.hoveredIcon = tintIcon((ImageIcon) icon, new Color(255, 102, 0)); // Brand Orange for hover
            this.selectedIcon = tintIcon((ImageIcon) icon, Color.WHITE); // Pure White for selected gradient pill background
        } else if (icon == null) {
            this.originalIcon = null;
            this.normalIcon = null;
            this.hoveredIcon = null;
            this.selectedIcon = null;
        }
        updateIconState();
    }

    private void updateIconState() {
        if (selected) {
            super.setIcon(selectedIcon != null ? selectedIcon : originalIcon);
        } else if (hovered) {
            super.setIcon(hoveredIcon != null ? hoveredIcon : originalIcon);
        } else {
            super.setIcon(normalIcon != null ? normalIcon : originalIcon);
        }
    }

    private ImageIcon tintIcon(ImageIcon originalIcon, Color color) {
        if (originalIcon == null) return null;
        Image img = originalIcon.getImage();
        
        // Wait for image loading if necessary
        if (img.getWidth(null) < 0) {
            img = new ImageIcon(img).getImage();
        }
        
        int w = img.getWidth(null);
        int h = img.getHeight(null);
        if (w <= 0 || h <= 0) return originalIcon;
        
        BufferedImage bufferedImage = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = bufferedImage.createGraphics();
        
        // Paint original
        g2.drawImage(img, 0, 0, null);
        // Paint tinted color over original non-transparent pixels
        g2.setComposite(AlphaComposite.SrcAtop);
        g2.setColor(color);
        g2.fillRect(0, 0, w, h);
        
        g2.dispose();
        return new ImageIcon(bufferedImage);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Capsule/pill margins
        int marginX = 12;
        int marginY = 4;
        int rx = w - 2 * marginX;
        int ry = h - 2 * marginY;

        if (selected) {
            // Modern Orange-to-Coral Gradient Pill
            GradientPaint gp = new GradientPaint(
                marginX, marginY, new Color(255, 126, 0),
                marginX + rx, marginY, new Color(255, 75, 43)
            );
            g2.setPaint(gp);
            g2.fillRoundRect(marginX, marginY, rx, ry, 16, 16);
        } else if (hovered) {
            // Subtle modern light orange background when hovered
            g2.setColor(new Color(255, 240, 229));
            g2.fillRoundRect(marginX, marginY, rx, ry, 16, 16);
        }

        g2.dispose();
        
        // Let JLabel paint text and dynamically tinted icon on top of the background
        super.paintComponent(g);
    }
}
