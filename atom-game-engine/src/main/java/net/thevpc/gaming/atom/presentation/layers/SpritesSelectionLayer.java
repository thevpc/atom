package net.thevpc.gaming.atom.presentation.layers;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;
import net.thevpc.gaming.atom.model.Player;
import net.thevpc.gaming.atom.model.Sprite;
import net.thevpc.gaming.atom.model.ViewBox;
import net.thevpc.gaming.atom.presentation.Scene;

/** Draws selection rings in screen coordinates after the isometric terrain. */
public class SpritesSelectionLayer extends DefaultLayer {
    private final Color color;

    public SpritesSelectionLayer() {
        this(Color.GREEN);
    }

    public SpritesSelectionLayer(Color color) {
        this(SCREEN_DECORATION_LAYER, color);
    }

    public SpritesSelectionLayer(int layer, Color color) {
        this.color = color;
        setLayer(layer);
    }

    @Override
    public void draw(LayerDrawingContext context) {
        Graphics2D graphics = context.getGraphics();
        Scene scene = context.getScene();
        Stroke oldStroke = graphics.getStroke();
        Color oldColor = graphics.getColor();
        float phase = (scene.getFrame() % 24) / 24f;
        graphics.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND, 1f, new float[]{5f, 4f}, phase * 9f));
        graphics.setColor(color);
        for (Player player : scene.getControlPlayers()) {
            for (Sprite sprite : player.getSelection().getSelectedSprites()) {
                ViewBox bounds = scene.getLayoutBox(sprite);
                if (bounds.getWidth() <= 0 || bounds.getHeight() <= 0) continue;
                int ringWidth = Math.max(22, bounds.getWidth() + 4);
                int ringHeight = Math.max(10, Math.min(18, ringWidth / 3));
                graphics.drawOval((int) bounds.getCenterX() - ringWidth / 2,
                        bounds.getY() + bounds.getHeight() - ringHeight / 2,
                        ringWidth, ringHeight);
            }
        }
        graphics.setStroke(oldStroke);
        graphics.setColor(oldColor);
    }
}
