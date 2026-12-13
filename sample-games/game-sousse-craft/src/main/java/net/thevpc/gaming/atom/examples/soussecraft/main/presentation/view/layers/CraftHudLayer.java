package net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.layers;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import net.thevpc.gaming.atom.model.Player;
import net.thevpc.gaming.atom.model.Sprite;
import net.thevpc.gaming.atom.model.ViewBox;
import net.thevpc.gaming.atom.presentation.Scene;
import net.thevpc.gaming.atom.presentation.layers.DefaultLayer;
import net.thevpc.gaming.atom.presentation.layers.LayerDrawingContext;
import net.thevpc.gaming.atom.examples.soussecraft.main.business.tasks.BuildMainTask;
import net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker;
import net.thevpc.gaming.atom.examples.soussecraft.main.presentation.controller.MainController;

/** Compact command bar and live drag-selection overlay. */
public class CraftHudLayer extends DefaultLayer {
    private static final int HEIGHT = 132;
    private final MainController controls;

    public CraftHudLayer(MainController controls) {
        this.controls = controls;
        setLayer(SCREEN_DASHBOARD_LAYER);
    }

    public static int top(Scene scene) {
        return scene.getCamera().getViewPort().getHeight() - HEIGHT;
    }

    public static Rectangle buildButton(Scene scene) {
        ViewBox vp = scene.getCamera().getViewPort();
        return new Rectangle(vp.getWidth() - 275, top(scene) + 32, 250, 48);
    }

    @Override
    public void draw(LayerDrawingContext context) {
        Scene scene = context.getScene();
        Graphics2D g = context.getGraphics();
        ViewBox vp = scene.getCamera().getViewPort();
        int width = vp.getWidth();
        int y = top(scene);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(11, 19, 31, 240));
        g.fillRoundRect(12, y + 8, width - 24, HEIGHT - 16, 22, 22);
        g.setColor(new Color(57, 190, 203));
        g.fillRoundRect(28, y + 24, 5, HEIGHT - 48, 5, 5);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.setColor(Color.WHITE);
        g.drawString("SOUSSE CRAFT", 50, y + 47);
        Player player = scene.getControlPlayer();
        int workers = 0;
        boolean placing = false;
        if (player != null) {
            for (Sprite sprite : player.getSelection().getSelectedSprites()) {
                if (sprite instanceof Worker) {
                    workers++;
                    placing |= sprite.getMainTask() instanceof BuildMainTask
                            && !((BuildMainTask) sprite.getMainTask()).canBuild();
                }
            }
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g.setColor(new Color(178, 198, 209));
        g.drawString(workers == 0 ? "Select workers with a click or drag" :
                workers + (workers == 1 ? " worker selected" : " workers selected"), 50, y + 73);
        g.drawString(placing ? "Build mode: click clear ground to place the center" :
                "Right click: move  •  Drag: select group  •  Arrows: pan", 50, y + 99);
        Rectangle button = buildButton(scene);
        g.setColor(workers == 0 ? new Color(55, 69, 79) : new Color(24, 128, 143));
        g.fillRoundRect(button.x, button.y, button.width, button.height, 13, 13);
        g.setColor(workers == 0 ? new Color(107, 121, 130) : new Color(68, 220, 227));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(button.x, button.y, button.width, button.height, 13, 13);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("BUILD COMMAND CENTER  [C]", button.x + 18, button.y + 30);

        Rectangle selection = controls.getSelectionRectangle();
        if (selection != null) {
            g.setColor(new Color(48, 210, 233, 55));
            g.fillRect(selection.x, selection.y, selection.width, selection.height);
            g.setColor(new Color(73, 224, 240));
            g.setStroke(new BasicStroke(2));
            g.drawRect(selection.x, selection.y, selection.width, selection.height);
        }
    }
}
