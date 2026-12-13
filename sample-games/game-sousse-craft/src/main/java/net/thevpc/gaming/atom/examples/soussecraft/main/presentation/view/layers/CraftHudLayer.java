package net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.layers;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Polygon;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import net.thevpc.gaming.atom.model.ModelBox;
import net.thevpc.gaming.atom.model.ModelPoint;
import net.thevpc.gaming.atom.util.AtomUtils;
import net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineServer;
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
        drawPlacementPreview(scene, g);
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
    private void drawPlacementPreview(Scene scene, Graphics2D g) {
        Player player = scene.getControlPlayer();
        ModelPoint pointer = controls.getHoverPoint();
        if (player == null || pointer == null || !(scene.getSceneEngine() instanceof MainEngineServer)) return;
        MainEngineServer engine = (MainEngineServer) scene.getSceneEngine();
        if (!engine.isPlacingCommandCenter(player.getId())) return;
        MainEngineServer.CommandCenterPlacement placement = engine.commandCenterPlacement(pointer);
        AffineTransform iso = AtomUtils.createIsometricTransform(scene.getCamera().getViewPort());
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 8; col++) {
                int cx = placement.x + col;
                int cy = placement.y + row;
                ViewBox cell = scene.toViewBox(new ModelBox(cx, cy, 1, 1));
                Polygon diamond = projectedCell(iso, cell);
                boolean blocked = placement.blocked[row][col];
                g.setColor(blocked ? new Color(245, 59, 68, 135) : new Color(41, 190, 245, 95));
                g.fillPolygon(diamond);
                g.setColor(blocked ? new Color(255, 83, 90, 230) : new Color(89, 225, 255, 185));
                g.setStroke(new BasicStroke(1.5f));
                g.drawPolygon(diamond);
            }
        }
        ViewBox footprint = scene.toViewBox(new ModelBox(placement.x, placement.y, 8, 4));
        Polygon outline = projectedCell(iso, footprint);
        g.setStroke(new BasicStroke(3f));
        g.setColor(placement.valid ? new Color(105, 231, 255) : new Color(255, 82, 89));
        g.drawPolygon(outline);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        int labelX = Math.max(8, Math.min(scene.getCamera().getViewPort().getWidth() - 140,
                (int) outline.getBounds().getCenterX() - 60));
        int labelY = Math.max(22, outline.getBounds().y - 8);
        g.setColor(new Color(8, 16, 26, 220));
        g.fillRoundRect(labelX - 5, labelY - 16, 132, 22, 8, 8);
        g.setColor(placement.valid ? new Color(122, 235, 255) : new Color(255, 111, 115));
        g.drawString(placement.valid ? "Click to build" : "Ground blocked", labelX, labelY);
    }

    private Polygon projectedCell(AffineTransform iso, ViewBox box) {
        int[] sx = {box.getX(), box.getX() + box.getWidth(), box.getX() + box.getWidth(), box.getX()};
        int[] sy = {box.getY(), box.getY(), box.getY() + box.getHeight(), box.getY() + box.getHeight()};
        Polygon polygon = new Polygon();
        for (int index = 0; index < 4; index++) {
            Point2D point = iso.transform(new Point2D.Double(sx[index], sy[index]), null);
            polygon.addPoint((int) Math.round(point.getX()), (int) Math.round(point.getY()));
        }
        return polygon;
    }

}
