package bloodbank.util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/**
 * Icon that draws the blood drop logo.
 */
public class BloodDropIcon implements Icon {

    private int size;
    private Color color;

    public BloodDropIcon(int size, Color color) {
        this.size = size;
        this.color = color;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double w = size * 0.75;
        double left = x + (size - w) / 2;

        Path2D.Double drop = new Path2D.Double();
        drop.moveTo(x + size / 2.0, y);
        drop.curveTo(left + w * 0.9, y + size * 0.35, left + w, y + size * 0.55, left + w, y + size * 0.65);
        drop.curveTo(left + w, y + size * 0.85, left + w * 0.78, y + size, x + size / 2.0, y + size);
        drop.curveTo(left + w * 0.22, y + size, left, y + size * 0.85, left, y + size * 0.65);
        drop.curveTo(left, y + size * 0.55, left + w * 0.1, y + size * 0.35, x + size / 2.0, y);
        drop.closePath();

        g2.setColor(color);
        g2.fill(drop);

        g2.setColor(new Color(255, 255, 255, 120));
        g2.fillOval((int) (left + w * 0.22), (int) (y + size * 0.55), (int) (w * 0.18), (int) (size * 0.2));
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}
