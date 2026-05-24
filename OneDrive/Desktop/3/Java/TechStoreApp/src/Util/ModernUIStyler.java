package Util;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import Custom_Component.MyButton;
import Custom_Component.MyTextField;

public class ModernUIStyler {

    public static final Color BG_LIGHT       = new Color(241, 245, 249); // slate-100
    public static final Color CARD_BG        = Color.WHITE;
    public static final Color BORDER_CLR     = new Color(226, 232, 240); // slate-200
    public static final Color TEXT_DARK      = new Color(15, 23, 42);     // slate-900
    public static final Color TEXT_MUTED     = new Color(100, 116, 139);  // slate-500
    public static final Color PRIMARY        = new Color(255, 102, 0);    // SmartHub Orange
    public static final Color PRIMARY_HOVER  = new Color(255, 122, 33);
    public static final Color PRIMARY_CLICK  = new Color(230, 92, 0);
    public static final Color INDIGO         = new Color(99, 102, 241);
    public static final Color INDIGO_HOVER   = new Color(120, 123, 243);
    public static final Color INDIGO_CLICK   = new Color(79, 70, 229);
    public static final Color HEADER_BG      = new Color(15, 23, 42);     // slate-900
    public static final Color INPUT_BORDER_CLR = new Color(100, 100, 100);

    static {
        UIManager.put("Component.borderColor", INPUT_BORDER_CLR);
        UIManager.put("Component.disabledBorderColor", new Color(140, 140, 140));
        UIManager.put("ComboBox.borderColor", INPUT_BORDER_CLR);
        UIManager.put("ComboBox.disabledBorderColor", new Color(140, 140, 140));
        UIManager.put("Button.borderColor", INPUT_BORDER_CLR);
        UIManager.put("Button.disabledBorderColor", new Color(140, 140, 140));
    }

    public static ImageIcon createEmojiIcon(String emoji, int size) {
        try {
            java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = img.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
            
            Font font = new Font("Segoe UI Emoji", Font.PLAIN, (int)(size * 0.72));
            g2.setFont(font);
            
            FontMetrics fm = g2.getFontMetrics();
            int width = fm.stringWidth(emoji);
            int x = (size - width) / 2;
            int y = ((size - fm.getHeight()) / 2) + fm.getAscent();
            
            g2.drawString(emoji, x, y);
            g2.dispose();
            return new ImageIcon(img);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static Color getHoverColor(Color bg) {
        if (bg == null) return PRIMARY_HOVER;
        int r = Math.min(255, (int) (bg.getRed() * 1.15));
        int g = Math.min(255, (int) (bg.getGreen() * 1.15));
        int b = Math.min(255, (int) (bg.getBlue() * 1.15));
        if (r > 240 && g > 240 && b > 240) {
            return new Color(241, 245, 249);
        }
        return new Color(r, g, b);
    }

    private static Color getClickColor(Color bg) {
        if (bg == null) return PRIMARY_CLICK;
        int r = (int) (bg.getRed() * 0.85);
        int g = (int) (bg.getGreen() * 0.85);
        int b = (int) (bg.getBlue() * 0.85);
        if (bg.getRed() > 240 && bg.getGreen() > 240 && bg.getBlue() > 240) {
            return new Color(226, 232, 240);
        }
        return new Color(r, g, b);
    }

    public static void styleDialog(JDialog dialog) {
        Container contentPane = dialog.getContentPane();
        contentPane.setBackground(BG_LIGHT);
        styleContainer(contentPane, contentPane);
        dialog.revalidate();
        dialog.repaint();
    }

    public static void stylePanel(JPanel panel) {
        panel.setBackground(BG_LIGHT);
        styleContainer(panel, panel);
        panel.revalidate();
        panel.repaint();
    }

    private static boolean isCustomHeaderColor(Color c) {
        if (c == null) return false;
        if (c.equals(PRIMARY) || c.equals(new Color(255, 153, 0)) || 
            c.equals(new Color(23, 37, 84)) || c.equals(new Color(0, 204, 204)) ||
            c.equals(new Color(24, 34, 54)) || c.equals(HEADER_BG)) {
            return true;
        }
        int r = c.getRed();
        int g = c.getGreen();
        int b = c.getBlue();
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        if (max < 90) {
            return true;
        }
        if ((max - min) > 80) {
            return true;
        }
        return false;
    }

    private static boolean isStatusColor(Color c) {
        if (c == null) return false;
        int r = c.getRed();
        int g = c.getGreen();
        int b = c.getBlue();
        if (r > 180 && g < 100 && b < 100) return true; // Red/orange warning
        if (g > 120 && r < 120 && b < 120) return true; // Green success
        return false;
    }

    public static void styleDateChooser(com.toedter.calendar.JDateChooser dc) {
        if (Boolean.TRUE.equals(dc.getClientProperty("ModernUI.dateChooserStyled"))) {
            return;
        }
        dc.putClientProperty("ModernUI.dateChooserStyled", Boolean.TRUE);

        dc.setOpaque(true);
        dc.setBackground(Color.WHITE);
        dc.setPreferredSize(new Dimension(Math.max(dc.getPreferredSize().width, 150), 32));
        
        Border defaultBorder = new RoundedBorder(8, INPUT_BORDER_CLR, 1);
        Border focusBorder = new RoundedBorder(8, PRIMARY, 2);
        
        dc.setBorder(defaultBorder);
        
        com.toedter.calendar.IDateEditor editor = dc.getDateEditor();
        JTextField tf = null;
        if (editor instanceof JTextField) {
            tf = (JTextField) editor;
            tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            tf.setForeground(TEXT_DARK);
            tf.setBackground(Color.WHITE);
            tf.setOpaque(false);
            tf.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        }
        
        JButton btn = dc.getCalendarButton();
        if (btn != null) {
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setOpaque(false);
            btn.setContentAreaFilled(false);
            btn.setBackground(Color.WHITE);
            btn.putClientProperty("JButton.buttonType", "square");
            
            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    btn.setOpaque(true);
                    btn.setContentAreaFilled(true);
                    btn.setBackground(new Color(241, 245, 249));
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    btn.setOpaque(false);
                    btn.setContentAreaFilled(false);
                }
                public void mousePressed(java.awt.event.MouseEvent evt) {
                    btn.setOpaque(true);
                    btn.setContentAreaFilled(true);
                    btn.setBackground(new Color(226, 232, 240));
                }
            });
        }
        
        final JTextField finalTf = tf;
        final JButton finalBtn = btn;
        
        java.awt.event.FocusListener fl = new java.awt.event.FocusListener() {
            public void focusGained(java.awt.event.FocusEvent e) {
                dc.setBorder(focusBorder);
                dc.repaint();
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                SwingUtilities.invokeLater(() -> {
                    boolean tfFocused = (finalTf != null && finalTf.hasFocus());
                    boolean btnFocused = (finalBtn != null && finalBtn.hasFocus());
                    if (!tfFocused && !btnFocused) {
                        dc.setBorder(defaultBorder);
                        dc.repaint();
                    }
                });
            }
        };
        
        if (tf != null) {
            tf.addFocusListener(fl);
        }
        if (btn != null) {
            btn.addFocusListener(fl);
        }
        
        try {
            java.lang.reflect.Field popupField = com.toedter.calendar.JDateChooser.class.getDeclaredField("popup");
            popupField.setAccessible(true);
            JPopupMenu popup = (JPopupMenu) popupField.get(dc);
            if (popup != null) {
                popup.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
                    public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                        dc.setBorder(focusBorder);
                        dc.repaint();
                    }
                    public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {
                        SwingUtilities.invokeLater(() -> {
                            boolean tfFocused = (finalTf != null && finalTf.hasFocus());
                            boolean btnFocused = (finalBtn != null && finalBtn.hasFocus());
                            if (!tfFocused && !btnFocused) {
                                dc.setBorder(defaultBorder);
                                dc.repaint();
                            }
                        });
                    }
                    public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {
                        SwingUtilities.invokeLater(() -> {
                            boolean tfFocused = (finalTf != null && finalTf.hasFocus());
                            boolean btnFocused = (finalBtn != null && finalBtn.hasFocus());
                            if (!tfFocused && !btnFocused) {
                                dc.setBorder(defaultBorder);
                                dc.repaint();
                            }
                        });
                    }
                });
            }
        } catch (Exception ex) {
            // Fallback silently if reflection fails on different versions
        }
        
        dc.revalidate();
        dc.repaint();
    }

    private static void styleContainer(Container container, Container root) {
        for (Component c : container.getComponents()) {
            if (c instanceof JPanel) {
                JPanel p = (JPanel) c;
                String className = p.getClass().getName();
                
                // Style DateChooser specifically
                if (className.equals("com.toedter.calendar.JDateChooser")) {
                    styleDateChooser((com.toedter.calendar.JDateChooser) p);
                    continue;
                }
                
                // Skip internal components of JDateChooser or WebcamPanel to prevent breaking them
                if (className.startsWith("com.toedter.calendar") || 
                    className.startsWith("com.github.sarxos") || 
                    className.contains("WebcamPanel") ||
                    className.contains("DateChooser")) {
                    continue;
                }
                
                if (p == root) {
                    p.setOpaque(true);
                    p.setBackground(BG_LIGHT);
                } else if (isCustomHeaderColor(p.getBackground()) || "pnlHeader".equals(p.getName()) || "pnlHeader".equals(p.getAccessibleContext().getAccessibleName())) {
                    p.setOpaque(true);
                    p.setBackground(HEADER_BG);
                    p.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, PRIMARY));
                } else {
                    Border currentBorder = p.getBorder();
                    boolean hasTitledBorder = (currentBorder instanceof TitledBorder);
                    
                    // Walk up to find if we are inside a JDialog
                    boolean isInsideDialog = false;
                    Component temp = p;
                    while (temp != null) {
                        if (temp instanceof JDialog) {
                            isInsideDialog = true;
                            break;
                        }
                        temp = temp.getParent();
                    }
                    if (!isInsideDialog && root != null) {
                        temp = root;
                        while (temp != null) {
                            if (temp instanceof JDialog) {
                                isInsideDialog = true;
                                break;
                            }
                            temp = temp.getParent();
                        }
                    }
                    
                    boolean hasCustomRoundedBorder = false;
                    if (currentBorder instanceof RoundedBorder) {
                        hasCustomRoundedBorder = true;
                    } else if (currentBorder instanceof CompoundBorder) {
                        CompoundBorder cb = (CompoundBorder) currentBorder;
                        if (cb.getOutsideBorder() instanceof RoundedBorder || cb.getInsideBorder() instanceof RoundedBorder) {
                            hasCustomRoundedBorder = true;
                        }
                    }

                    if (isInsideDialog) {
                        if (hasTitledBorder) {
                            p.setOpaque(true);
                            p.setBackground(CARD_BG);
                            TitledBorder tb = (TitledBorder) currentBorder;
                            tb.setTitleFont(new Font("Segoe UI", Font.BOLD, 14));
                            tb.setTitleColor(PRIMARY);
                            tb.setBorder(new RoundedBorder(12, BORDER_CLR));
                        } else {
                            // Strip rounded card borders inside JDialog
                            if (hasCustomRoundedBorder) {
                                p.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
                            }
                            
                            // Root dialog content panels should fill the space completely with no rounded border
                            if (p.getParent() == root || p == root) {
                                p.setOpaque(true);
                                p.setBackground(CARD_BG);
                            } else {
                                // Transparent nested panels
                                p.setOpaque(false);
                            }
                        }
                    } else {
                        // Standard tab/panel card styling
                        boolean hasVisibleBorder = hasTitledBorder || (currentBorder != null && !(currentBorder instanceof EmptyBorder));
                        boolean isDirectChildOfRoot = (p.getParent() == root);
                        
                        if (hasTitledBorder) {
                            p.setOpaque(true);
                            p.setBackground(CARD_BG);
                            TitledBorder tb = (TitledBorder) currentBorder;
                            tb.setTitleFont(new Font("Segoe UI", Font.BOLD, 14));
                            tb.setTitleColor(PRIMARY);
                            tb.setBorder(new RoundedBorder(12, BORDER_CLR));
                        } else if (hasVisibleBorder) {
                            p.setOpaque(true);
                            p.setBackground(CARD_BG);
                            p.setBorder(BorderFactory.createCompoundBorder(
                                new RoundedBorder(12, BORDER_CLR),
                                BorderFactory.createEmptyBorder(10, 10, 10, 10)
                            ));
                        } else if (isDirectChildOfRoot) {
                            p.setOpaque(true);
                            p.setBackground(CARD_BG);
                            Insets insets = (currentBorder instanceof EmptyBorder) ? ((EmptyBorder)currentBorder).getBorderInsets(p) : new Insets(15, 15, 15, 15);
                            p.setBorder(BorderFactory.createCompoundBorder(
                                new RoundedBorder(12, BORDER_CLR),
                                BorderFactory.createEmptyBorder(insets.top, insets.left, insets.bottom, insets.right)
                            ));
                        } else {
                            p.setOpaque(false);
                            if (currentBorder instanceof EmptyBorder) {
                                // Keep empty border for designed spacing
                            } else {
                                p.setBorder(BorderFactory.createEmptyBorder());
                            }
                        }
                    }
                }
                styleContainer(p, root);
            } else if (c instanceof JScrollPane) {
                JScrollPane sp = (JScrollPane) c;
                sp.setBorder(new RoundedBorder(8, BORDER_CLR));
                sp.getViewport().setBackground(CARD_BG);
                styleContainer(sp.getViewport(), root);
            } else if (c instanceof JTable) {
                JTable t = (JTable) c;
                styleTable(t);
            } else if (c instanceof JComboBox) {
                JComboBox<?> cb = (JComboBox<?>) c;
                cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                cb.setBackground(Color.WHITE);
                cb.setFocusable(false);
                cb.putClientProperty("JComponent.roundRect", true);
            } else if (c instanceof JCheckBox) {
                JCheckBox cb = (JCheckBox) c;
                cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                cb.setForeground(TEXT_DARK);
                cb.setBackground(CARD_BG);
                cb.setFocusable(false);
            } else if (c instanceof MyButton) {
                MyButton b = (MyButton) c;
                b.setRound(12);
                Color originalBg = b.getBackground();
                Color hoverColor = getHoverColor(originalBg);
                Color clickColor = getClickColor(originalBg);
                b.setColorHover(hoverColor);
                b.setColorClick(clickColor);
            } else if (c instanceof JButton) {
                JButton b = (JButton) c;
                b.setFont(new Font("Segoe UI", Font.BOLD, 13));
                b.setFocusPainted(false);
                b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                
                // Bo góc native bằng FlatLaf để không bao giờ bị loang màu góc hình chữ nhật
                b.putClientProperty("JButton.arc", 12);
                b.setMargin(new Insets(6, 16, 6, 16));
                
                Color originalBg = b.getBackground();
                if (originalBg != null && !originalBg.equals(new Color(240, 240, 240)) && 
                    !originalBg.equals(UIManager.getColor("Button.background"))) {
                    b.setForeground(Color.WHITE);
                    
                    Color hoverColor = getHoverColor(originalBg);
                    Color clickColor = getClickColor(originalBg);
                    
                    // Gỡ bỏ MouseListener cũ của ModernUIStyler (nếu có) để tránh trùng lặp
                    java.awt.event.MouseListener oldListener = (java.awt.event.MouseListener) b.getClientProperty("ModernUI.buttonMouseListener");
                    if (oldListener != null) {
                        b.removeMouseListener(oldListener);
                    }
                    
                    java.awt.event.MouseListener newListener = new java.awt.event.MouseAdapter() {
                        public void mouseEntered(java.awt.event.MouseEvent evt) {
                            b.setBackground(hoverColor);
                        }
                        public void mouseExited(java.awt.event.MouseEvent evt) {
                            b.setBackground(originalBg);
                        }
                        public void mousePressed(java.awt.event.MouseEvent evt) {
                            b.setBackground(clickColor);
                        }
                        public void mouseReleased(java.awt.event.MouseEvent evt) {
                            b.setBackground(hoverColor);
                        }
                    };
                    b.addMouseListener(newListener);
                    b.putClientProperty("ModernUI.buttonMouseListener", newListener);
                } else {
                    b.setBackground(Color.WHITE);
                    b.setForeground(TEXT_DARK);
                    
                    // Gỡ bỏ MouseListener cũ của ModernUIStyler (nếu có) để tránh trùng lặp
                    java.awt.event.MouseListener oldListener = (java.awt.event.MouseListener) b.getClientProperty("ModernUI.buttonMouseListener");
                    if (oldListener != null) {
                        b.removeMouseListener(oldListener);
                    }
                    
                    java.awt.event.MouseListener newListener = new java.awt.event.MouseAdapter() {
                        public void mouseEntered(java.awt.event.MouseEvent evt) {
                            b.setBackground(new Color(241, 245, 249));
                        }
                        public void mouseExited(java.awt.event.MouseEvent evt) {
                            b.setBackground(Color.WHITE);
                        }
                        public void mousePressed(java.awt.event.MouseEvent evt) {
                            b.setBackground(new Color(226, 232, 240));
                        }
                        public void mouseReleased(java.awt.event.MouseEvent evt) {
                            b.setBackground(new Color(241, 245, 249));
                        }
                    };
                    b.addMouseListener(newListener);
                    b.putClientProperty("ModernUI.buttonMouseListener", newListener);
                }
            } else if (c instanceof MyTextField) {
                MyTextField tf = (MyTextField) c;
                tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                tf.setRound(10);
                tf.setBorderColor(INPUT_BORDER_CLR);
                tf.setColorFocus(PRIMARY);
                if (tf.isEditable() && tf.isEnabled()) {
                    tf.setBackground(Color.WHITE);
                } else {
                    tf.setBackground(new Color(226, 232, 240));
                }
            } else if (c instanceof JTextField) {
                JTextField tf = (JTextField) c;
                tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                if (tf.isEditable() && tf.isEnabled()) {
                    tf.setBackground(new Color(248, 250, 252));
                    tf.setCaretColor(PRIMARY);
                    
                    Border defaultBorder = BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, INPUT_BORDER_CLR, 1),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)
                    );
                    Border focusBorder = BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, PRIMARY, 2),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)
                    );
                    
                    tf.setBorder(defaultBorder);
                    tf.addFocusListener(new java.awt.event.FocusListener() {
                        public void focusGained(java.awt.event.FocusEvent e) {
                            tf.setBorder(focusBorder);
                            tf.setBackground(Color.WHITE);
                        }
                        public void focusLost(java.awt.event.FocusEvent e) {
                            tf.setBorder(defaultBorder);
                            tf.setBackground(new Color(248, 250, 252));
                        }
                    });
                } else {
                    tf.setBackground(new Color(226, 232, 240));
                    tf.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, INPUT_BORDER_CLR, 1),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)
                    ));
                }
            } else if (c instanceof JTextArea) {
                JTextArea ta = (JTextArea) c;
                ta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                if (ta.isEditable() && ta.isEnabled()) {
                    ta.setBackground(new Color(248, 250, 252));
                    ta.setCaretColor(PRIMARY);
                    
                    Border defaultBorder = BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, INPUT_BORDER_CLR, 1),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)
                    );
                    Border focusBorder = BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, PRIMARY, 2),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)
                    );
                    
                    ta.setBorder(defaultBorder);
                    ta.addFocusListener(new java.awt.event.FocusListener() {
                        public void focusGained(java.awt.event.FocusEvent e) {
                            ta.setBorder(focusBorder);
                            ta.setBackground(Color.WHITE);
                        }
                        public void focusLost(java.awt.event.FocusEvent e) {
                            ta.setBorder(defaultBorder);
                            ta.setBackground(new Color(248, 250, 252));
                        }
                    });
                } else {
                    ta.setBackground(new Color(226, 232, 240));
                    ta.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, INPUT_BORDER_CLR, 1),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)
                    ));
                }
            } else if (c instanceof JLabel) {
                JLabel l = (JLabel) c;
                Container parent = l.getParent();
                boolean isParentHeader = parent != null && isCustomHeaderColor(parent.getBackground());
                
                if (l.getFont().getSize() > 20) {
                    l.setFont(new Font("Segoe UI", Font.BOLD, l.getFont().getSize()));
                    if (isParentHeader || l.getForeground().equals(Color.WHITE)) {
                        l.setForeground(Color.WHITE);
                    } else {
                        l.setForeground(PRIMARY);
                    }
                } else {
                    l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    if (isParentHeader || l.getForeground().equals(Color.WHITE)) {
                        l.setForeground(Color.WHITE);
                    } else if (isStatusColor(l.getForeground())) {
                        // Preserve status color (like red warning or green success)
                    } else {
                        l.setForeground(TEXT_DARK);
                    }
                }
            }
        }
    }

    private static void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT_DARK);
        table.setBackground(Color.WHITE);
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER_CLR);
        table.setSelectionBackground(new Color(241, 245, 249));
        table.setSelectionForeground(TEXT_DARK);
        
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(Color.WHITE);
        header.setForeground(TEXT_MUTED);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR));
    }

    public static class RoundedBorder extends AbstractBorder {
        private final int radius;
        private final Color color;
        private final int thickness;

        public RoundedBorder(int radius, Color color) {
            this(radius, color, 1);
        }

        public RoundedBorder(int radius, Color color, int thickness) {
            this.radius = radius;
            this.color = color;
            this.thickness = thickness;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(radius / 2 + 1, radius / 2 + 1, radius / 2 + 1, radius / 2 + 1);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets i) {
            i.set(radius / 2 + 1, radius / 2 + 1, radius / 2 + 1, radius / 2 + 1);
            return i;
        }
    }
}
