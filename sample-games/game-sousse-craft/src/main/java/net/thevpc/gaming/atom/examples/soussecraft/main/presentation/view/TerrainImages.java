package net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Random;

/** Small generated terrain textures for the six world-map symbols. */
public final class TerrainImages {
    private TerrainImages() {}

    public static Image[] create() {
        Color[] colors = {
            new Color(98, 150, 80), new Color(203, 177, 112),
            new Color(50, 113, 159), new Color(112, 116, 112),
            new Color(61, 122, 68), new Color(166, 143, 102)
        };
        Image[] images = new Image[colors.length];
        for (int type = 0; type < colors.length; type++) {
            BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(colors[type]);
            g.fillRect(0, 0, 64, 64);
            Random random = new Random(1907 + type * 71);
            for (int i = 0; i < 38; i++) {
                int x = random.nextInt(64);
                int y = random.nextInt(64);
                int shade = i % 2 == 0 ? 24 : -18;
                Color c = colors[type];
                g.setColor(new Color(clamp(c.getRed() + shade), clamp(c.getGreen() + shade),
                        clamp(c.getBlue() + shade), 110));
                g.fillOval(x, y, 2 + random.nextInt(6), 2 + random.nextInt(4));
            }
            if (type == 2) {
                g.setColor(new Color(174, 218, 228, 130));
                for (int y = 10; y < 64; y += 18) g.drawArc(5, y, 55, 12, 20, 110);
            } else if (type == 4) {
                g.setColor(new Color(32, 85, 45, 150));
                for (int i = 0; i < 8; i++) g.fillOval(random.nextInt(58), random.nextInt(58), 9, 9);
            } else if (type == 5) {
                g.setColor(new Color(215, 195, 151, 90));
                g.drawLine(0, 18, 64, 18);
                g.drawLine(0, 46, 64, 46);
            }
            g.dispose();
            images[type] = image;
        }
        return images;
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
