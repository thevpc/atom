package net.thevpc.gaming.atom.presentation;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.BasicStroke;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import net.thevpc.gaming.atom.model.Sprite;
import net.thevpc.gaming.atom.model.ViewBox;

/** Expanding, fading destination marker anchored to its projected map tile. */
public class LocationIndicatorView extends DefaultSpriteView {
    private final Color color;

    public LocationIndicatorView() {
        this(Color.ORANGE);
    }

    public LocationIndicatorView(Color color) {
        this.color = color;
    }

    @Override
    public void draw(SpriteDrawingContext context) {
        Sprite sprite = context.getSprite();
        Graphics2D graphics = context.getGraphics();
        ViewBox tile = context.getScene().getLayoutBox(sprite);
        double remaining = Math.max(0, Math.min(1, sprite.getLife() / sprite.getMaxLife()));
        int diameter = (int) (12 + (1 - remaining) * 24);
        int centerX = (int) tile.getCenterX();
        int centerY = tile.getY() + tile.getHeight() / 2;
        Composite oldComposite = graphics.getComposite();
        Stroke oldStroke = graphics.getStroke();
        Color oldColor = graphics.getColor();
        graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                (float) Math.max(0.05, remaining)));
        graphics.setStroke(new BasicStroke(2.5f));
        graphics.setColor(color);
        graphics.drawOval(centerX - diameter / 2, centerY - diameter / 4,
                diameter, diameter / 2);
        graphics.fillOval(centerX - 2, centerY - 2, 4, 4);
        graphics.setComposite(oldComposite);
        graphics.setStroke(oldStroke);
        graphics.setColor(oldColor);
    }

    @Override
    public Shape getShape(Sprite sprite, Scene scene) {
        ViewBox tile = scene.getLayoutBox(sprite);
        return new Ellipse2D.Double(tile.getCenterX() - 18,
                tile.getY() + tile.getHeight() / 2.0 - 9, 36, 18);
    }
}
