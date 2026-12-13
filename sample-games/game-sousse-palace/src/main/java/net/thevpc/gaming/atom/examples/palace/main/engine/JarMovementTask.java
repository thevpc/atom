package net.thevpc.gaming.atom.examples.palace.main.engine;

import net.thevpc.gaming.atom.engine.SceneEngine;
import net.thevpc.gaming.atom.engine.maintasks.MotionSpriteMainTask;
import net.thevpc.gaming.atom.examples.palace.main.model.Jar;
import net.thevpc.gaming.atom.examples.palace.main.model.Stair;
import net.thevpc.gaming.atom.model.ModelPoint;
import net.thevpc.gaming.atom.model.Sprite;
import net.thevpc.gaming.atom.model.Tile;

/** Gravity for pushable props. The Prince moves the jar only when its path is free. */
public class JarMovementTask implements MotionSpriteMainTask {
    @Override
    public boolean nextFrame(SceneEngine engine, Sprite sprite) {
        Jar jar = (Jar) sprite;
        double x = jar.getLocation().getX();
        double y = jar.getLocation().getY();
        double nextY = Math.min(engine.getModel().getSize().getHeight() - jar.getHeight(), y + 0.16);
        for (Tile tile : engine.getObstacleTiles()) {
            if (x + jar.getWidth() <= tile.getX() || x >= tile.getX() + tile.getWidth()) continue;
            if (y + jar.getHeight() <= tile.getY() + 0.0001
                    && nextY + jar.getHeight() > tile.getY()) {
                nextY = Math.min(nextY, tile.getY() - jar.getHeight());
            }
        }
        double centerX = x + jar.getWidth() / 2;
        for (Sprite sceneSprite : engine.getSprites()) {
            if (!(sceneSprite instanceof Stair)) continue;
            Stair stair = (Stair) sceneSprite;
            if (centerX < stair.getLocation().getX()
                    || centerX > stair.getLocation().getX() + stair.getWidth()) continue;
            double surface = stair.surfaceY(centerX);
            if (y + jar.getHeight() <= surface + 0.04
                    && nextY + jar.getHeight() >= surface - 0.0001) {
                nextY = Math.min(nextY, surface - jar.getHeight());
            }
        }
        jar.setLocation(new ModelPoint(x, nextY));
        return true;
    }
}
