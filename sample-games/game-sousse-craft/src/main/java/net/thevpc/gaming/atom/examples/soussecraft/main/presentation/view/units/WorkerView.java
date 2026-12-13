package net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.units;

import java.awt.Graphics2D;
import java.util.HashMap;
import java.util.Map;

import net.thevpc.gaming.atom.model.*;
import net.thevpc.gaming.atom.presentation.ImageSpriteView;
import net.thevpc.gaming.atom.presentation.OrientationImageSelector;
import net.thevpc.gaming.atom.presentation.Scene;
import net.thevpc.gaming.atom.presentation.SpriteDrawingContext;
import net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.etc.DashboardSupport;
import net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.etc.DashboardSpriteView;

/**
 * @author Taha Ben Salah (taha.bensalah@gmail.com)
 * @creationtime 10 dec. 2006 23:24:32
 */
public class WorkerView extends ImageSpriteView implements DashboardSpriteView {

    private DashboardSupport dashboardSupport;
    private final Map<Integer, WalkAnimation> walkAnimations = new HashMap<>();

    private static class WalkAnimation {
        ModelPoint previous;
        long frame = -1;
        double distance;
        boolean moving;
    }

    public WorkerView() {
        super("Worker.png", 6, 16);
        setImageSelector(new OrientationImageSelector(OrientationType.PLUS_ORIENTATION) {
            @Override
            protected int getImageIndex(Sprite sprite, Scene view, long frame, Orientation dir, int player, double speed) {
                WalkAnimation state = walkAnimations.computeIfAbsent(sprite.getId(), id -> new WalkAnimation());
                if (state.frame != view.getFrame()) {
                    ModelPoint current = sprite.getLocation();
                    double moved = state.previous == null ? 0 : current.distance(state.previous);
                    state.moving = moved > 0.01;
                    if (state.moving) state.distance += moved;
                    state.previous = current;
                    state.frame = view.getFrame();
                }
                int animation = state.moving ? (int) (state.distance * 3.2) % 4 : 0;
                boolean fighting = false;
                int dirIndex = 0;
                switch (dir) {
                    case SOUTH: {
                        dirIndex = 0;
                        break;
                    }
                    case NORTH: {
                        dirIndex = 1;
                        break;
                    }
                    case EAST: {
                        dirIndex = 2;
                        break;
                    }
                    case WEST: {
                        dirIndex = 3;
                        break;
                    }
                }
                return (player - 1) * 24 + dirIndex * 6 + animation;
            }
        });
        setMargin(new ViewPoint(7, 15));
        dashboardSupport = new DashboardSupport(this);
    }

    @Override
    public java.awt.Shape getShape(Sprite sprite, Scene scene) {
        ViewBox bounds = scene.getLayoutBox(sprite);
        return new java.awt.Rectangle(bounds.getX() + bounds.getWidth() / 2 - 15,
                bounds.getY() + bounds.getHeight() - 30, 30, 30);
    }

    @Override
    public void draw(SpriteDrawingContext context) {
        ViewBox bounds = context.getScene().getLayoutBox(context.getSprite());
        int width = 30;
        int height = 30;
        context.getGraphics().drawImage(getImage(context.getSprite(), context.getScene(), width, height),
                bounds.getX() + bounds.getWidth() / 2 - width / 2,
                bounds.getY() + bounds.getHeight() - height, null);
    }

    public void drawDetails(Sprite sprite, Graphics2D graphics, Scene view, ViewPoint point, ViewDimension dimension) {
        dashboardSupport.drawDetails(sprite, graphics, view, point, dimension);
    }
}
