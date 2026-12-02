/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author espin
 */
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.*;

public final class Design {

    private Design() {}

    public static final Color BG        = new Color(0xF0F9FF);
    public static final Color PANEL     = Color.WHITE;
    public static final Color SKY_100   = new Color(0xE0F2FE);
    public static final Color SKY_200   = new Color(0xBAE6FD);
    public static final Color SKY_300   = new Color(0x7DD3FC);
    public static final Color SKY       = new Color(0x0EA5E9);
    public static final Color SKY_DARK  = new Color(0x0369A1);
    public static final Color TEXT      = new Color(0x0C4A6E);
    public static final Color DANGER    = new Color(0xEF4444);

    
    public static void primaryButton(JButton b)   { style(b, SKY, Color.WHITE, null); }
    public static void secondaryButton(JButton b) { style(b, Color.WHITE, SKY_DARK, SKY); }
    public static void dangerButton(JButton b)    { style(b, DANGER, Color.WHITE, null); }

    private static void style(final JButton b, final Color base, Color fg, Color outline) {
        b.setUI(new FlatUI(base, fg, outline));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setForeground(fg);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static final class FlatUI extends BasicButtonUI {
        private final Color base, fg, outline;
        FlatUI(Color base, Color fg, Color outline) { this.base = base; this.fg = fg; this.outline = outline; }

        @Override public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            ButtonModel m = b.getModel();
            Color fill = base;
            if (!b.isEnabled())            fill = new Color(0xE2E8F0);
            else if (m.isPressed())        fill = base.darker().darker();
            else if (m.isRollover())       fill = outline != null ? SKY_100 : base.darker();

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = c.getWidth(), h = c.getHeight(), arc = Math.min(14, h);
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, arc, arc));
            if (outline != null && b.isEnabled()) {
                g2.setColor(outline);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f, w - 2.5f, h - 2.5f, arc, arc));
            }
            g2.setFont(b.getFont());
            FontMetrics fm = g2.getFontMetrics();
            String t = b.getText() == null ? "" : b.getText();
            while (fm.stringWidth(t) > w - 6 && g2.getFont().getSize() > 9) { // fit small buttons
                g2.setFont(g2.getFont().deriveFont(g2.getFont().getSize2D() - 1f));
                fm = g2.getFontMetrics();
            }
            g2.setColor(b.isEnabled() ? fg : new Color(0x94A3B8));
            g2.drawString(t, (w - fm.stringWidth(t)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    
    public static void styleField(JTextField t) {
        t.setForeground(TEXT);
        t.setBorder(new CompoundBorder(new LineBorder(SKY_300, 1, true), new EmptyBorder(1, 6, 1, 6)));
    }

    public static void styleList(JList<?> l) {
        l.setBackground(Color.WHITE);
        l.setForeground(TEXT);
        l.setSelectionBackground(SKY_200);
        l.setSelectionForeground(TEXT);
    }

    public static void styleTable(JTable t) {
        t.setBackground(Color.WHITE);
        t.setForeground(TEXT);
        t.setGridColor(SKY_100);
        t.setSelectionBackground(SKY_200);
        t.setSelectionForeground(TEXT);
        t.setShowVerticalLines(false);
        t.setRowHeight(Math.max(t.getRowHeight(), 24));
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tbl, v, sel, false, r, c);
                setForeground(TEXT);
                setBackground(sel ? SKY_200 : (r % 2 == 0 ? Color.WHITE : BG));
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
        JTableHeader h = t.getTableHeader();
        if (h != null) {
            h.setReorderingAllowed(false);
            h.setDefaultRenderer(new DefaultTableCellRenderer() {
                @Override public Component getTableCellRendererComponent(JTable tbl, Object v, boolean sel, boolean foc, int r, int c) {
                    super.getTableCellRendererComponent(tbl, v, false, false, r, c);
                    setBackground(SKY);
                    setForeground(Color.WHITE);
                    setFont(getFont().deriveFont(Font.BOLD));
                    setHorizontalAlignment(SwingConstants.LEFT);
                    setBorder(new EmptyBorder(4, 8, 4, 8));
                    return this;
                }
            });
        }
    }


    public static void apply(JFrame f) {
        install();                       
        f.getContentPane().setBackground(BG);
        walk(f.getContentPane());
    }

    private static boolean hooked = false;


    public static synchronized void install() {
        if (hooked) return;
        hooked = true;
        System.out.println("[Theme] sky-blue theme active");
        Toolkit.getDefaultToolkit().addAWTEventListener(ev -> {
            if (ev.getID() == java.awt.event.WindowEvent.WINDOW_OPENED && ev.getSource() instanceof JFrame) {
                final JFrame f = (JFrame) ev.getSource();
                SwingUtilities.invokeLater(() -> {
                    apply(f);
                    f.getContentPane().revalidate();
                    f.getContentPane().repaint();
                });
            }
        }, AWTEvent.WINDOW_EVENT_MASK);
    }

    private static boolean isSecondary(String t) {
        t = t == null ? "" : t.trim().toLowerCase();
        return t.equals("back") || t.equals("clear") || t.equals("cancel") || t.equals("close")
                || t.startsWith("create new");
    }

    private static boolean isDanger(String t) {
        t = t == null ? "" : t.trim().toLowerCase();
        return t.equals("logout") || t.equals("log out") || t.equals("delete") || t.equals("remove");
    }

    private static void walk(Container c) {
        for (Component x : c.getComponents()) {
            if (x instanceof JScrollBar) continue;                 
            if (x instanceof JButton) {
                JButton b = (JButton) x;
                if (isDanger(b.getText()))         dangerButton(b);
                else if (isSecondary(b.getText())) secondaryButton(b);
                else                               primaryButton(b);
                continue;
            }
            if (x instanceof JLabel) {
                styleLabel((JLabel) x);
            } else if (x instanceof JTextField) {          
                styleField((JTextField) x);
            } else if (x instanceof JComboBox) {
                x.setBackground(Color.WHITE);
                x.setForeground(TEXT);
                continue;                                          
            } else if (x instanceof JCheckBox) {
                ((JCheckBox) x).setOpaque(false);
                x.setForeground(TEXT);
            } else if (x instanceof JTable) {
                styleTable((JTable) x);
            } else if (x instanceof JList) {
                styleList((JList<?>) x);
            } else if (x instanceof JScrollPane) {
                JScrollPane sp = (JScrollPane) x;
                sp.setBorder(new LineBorder(SKY_300, 1, true));
                sp.getViewport().setBackground(Color.WHITE);
            } else if (x instanceof JPanel) {
                JPanel p = (JPanel) x;
                p.setOpaque(true);
                p.setBackground(Color.WHITE);
                p.setBorder(new LineBorder(SKY_300, 1, true));
            }
            if (x instanceof Container) walk((Container) x);
        }
    }

    private static void styleLabel(JLabel l) {
        String text = l.getText();
        if (text != null && text.startsWith("____")) {     
            l.setText("");
            Rectangle r = l.getBounds();
            l.setBounds(r.x, r.y + 8, r.width, 3);
            l.setOpaque(true);
            l.setBackground(SKY_300);
            return;
        }
        Font f = l.getFont();
        l.setForeground(f != null && f.getSize() >= 22 ? SKY_DARK : TEXT);  
    }
}

