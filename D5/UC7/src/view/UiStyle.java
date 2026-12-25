package view;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public final class UiStyle {

    public static final Color BACKGROUND = new Color(0xF4F6F9);
    public static final Color BORDER = new Color(0xD8DEE6);
    public static final Color PRIMARY = new Color(0x1F4E8C);
    public static final Color HEADER = new Color(0x15233A);
    public static final Color MUTED = new Color(0x5B6675);
    public static final Color INFO = new Color(0x2F6FCB);
    public static final Color WARNING = new Color(0xC77700);
    public static final Color SUCCESS = new Color(0x2E8B57);

    public enum Kind { INFO, WARNING, SUCCESS }

    private static final int CONTENT_WIDTH = 400;

    private UiStyle() { }

    public static JPanel header(String path) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(HEADER);
        bar.setBorder(new EmptyBorder(12, 18, 12, 18));
        JLabel label = new JLabel(path);
        label.setForeground(Color.WHITE);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        bar.add(label, BorderLayout.WEST);
        return bar;
    }

    public static JPanel screen() {
        JPanel panel = new ScreenPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));
        return panel;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 20f));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    public static JLabel subtitle(String text) {
        JLabel label = new JLabel(wrap(text));
        label.setForeground(MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(2, 0, 12, 0));
        return label;
    }

    public static JPanel card(String heading) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(12, 14, 12, 14)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (heading != null) {
            JLabel label = new JLabel(heading);
            label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
            label.setBorder(new EmptyBorder(0, 0, 8, 0));
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(label);
        }
        return card;
    }

    public static JPanel row(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(new EmptyBorder(3, 0, 3, 0));
        JLabel left = new JLabel(label);
        left.setForeground(MUTED);
        JLabel right = new JLabel(value);
        right.setFont(right.getFont().deriveFont(Font.BOLD));
        row.add(left, BorderLayout.WEST);
        row.add(right, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    public static JLabel text(String text) {
        JLabel label = new JLabel(wrap(text));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(2, 0, 2, 0));
        return label;
    }

    public static JPanel notice(Kind kind, String heading, String body) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(tint(colorOf(kind)));
        panel.setBorder(new CompoundBorder(new LineBorder(colorOf(kind), 1, true), new EmptyBorder(10, 12, 10, 12)));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(new JLabel(new StatusIcon(kind, 22)), BorderLayout.WEST);
        JLabel label = new JLabel("<html><div style='width:" + (CONTENT_WIDTH - 70) + "px'><b>"
                + heading + "</b><br>" + body + "</div></html>");
        panel.add(label, BorderLayout.CENTER);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
        return panel;
    }

    public static JPanel resultHeading(Kind kind, String heading, String body) {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(new JLabel(new StatusIcon(kind, 40)), BorderLayout.WEST);
        JLabel label = new JLabel("<html><span style='font-size:15px'><b>" + heading + "</b></span><br>"
                + "<span style='color:#5B6675'>" + body + "</span></html>");
        panel.add(label, BorderLayout.CENTER);
        panel.setBorder(new EmptyBorder(0, 0, 12, 0));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height + 12));
        return panel;
    }

    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 13f));
        button.setBorder(new EmptyBorder(9, 18, 9, 18));
        return button;
    }

    public static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(Color.WHITE);
        button.setForeground(PRIMARY);
        button.setFocusPainted(false);
        button.setBorder(new CompoundBorder(new LineBorder(PRIMARY, 1, true), new EmptyBorder(8, 16, 8, 16)));
        return button;
    }

    public static JPanel buttonBar(JButton... buttons) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bar.setOpaque(false);
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        bar.setBorder(new EmptyBorder(14, 0, 0, 0));
        for (JButton b : buttons) {
            bar.add(b);
        }
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, bar.getPreferredSize().height));
        return bar;
    }

    public static Component gap() {
        return Box.createVerticalStrut(12);
    }

    public static JScrollPane scroll(JComponent content) {
        JScrollPane pane = new JScrollPane(content);
        pane.setBorder(null);
        pane.getViewport().setBackground(BACKGROUND);
        pane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pane.getVerticalScrollBar().setUnitIncrement(16);
        return pane;
    }

    private static String wrap(String text) {
        return "<html><div style='width:" + CONTENT_WIDTH + "px'>" + text + "</div></html>";
    }

    private static Color colorOf(Kind kind) {
        switch (kind) {
            case WARNING: return WARNING;
            case SUCCESS: return SUCCESS;
            default: return INFO;
        }
    }

    private static Color tint(Color c) {
        return new Color(255 - (255 - c.getRed()) / 9, 255 - (255 - c.getGreen()) / 9, 255 - (255 - c.getBlue()) / 9);
    }

    private static final class ScreenPanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) { return 16; }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) { return r.height; }

        @Override
        public boolean getScrollableTracksViewportWidth() { return true; }

        @Override
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private static final class StatusIcon implements Icon {
        private final Kind kind;
        private final int size;

        StatusIcon(Kind kind, int size) {
            this.kind = kind;
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(colorOf(kind));
            g2.fillOval(x, y, size, size);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(size / 9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (kind == Kind.SUCCESS) {
                g2.drawLine(x + size * 27 / 100, y + size * 52 / 100, x + size * 43 / 100, y + size * 68 / 100);
                g2.drawLine(x + size * 43 / 100, y + size * 68 / 100, x + size * 73 / 100, y + size * 35 / 100);
            } else if (kind == Kind.WARNING) {
                g2.drawLine(x + size / 2, y + size * 25 / 100, x + size / 2, y + size * 58 / 100);
                g2.fillOval(x + size / 2 - size / 14, y + size * 70 / 100, size / 7, size / 7);
            } else {
                g2.fillOval(x + size / 2 - size / 14, y + size * 22 / 100, size / 7, size / 7);
                g2.drawLine(x + size / 2, y + size * 45 / 100, x + size / 2, y + size * 75 / 100);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() { return size; }

        @Override
        public int getIconHeight() { return size; }
    }
}
