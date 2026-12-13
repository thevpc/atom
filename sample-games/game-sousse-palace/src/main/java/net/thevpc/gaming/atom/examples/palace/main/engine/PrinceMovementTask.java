package net.thevpc.gaming.atom.examples.palace.main.engine;

import net.thevpc.gaming.atom.engine.SceneEngine;
import net.thevpc.gaming.atom.engine.maintasks.MotionSpriteMainTask;
import net.thevpc.gaming.atom.examples.palace.main.model.Prince;
import net.thevpc.gaming.atom.examples.palace.main.model.Jar;
import net.thevpc.gaming.atom.examples.palace.main.model.Stair;
import net.thevpc.gaming.atom.examples.palace.main.model.Ladder;
import net.thevpc.gaming.atom.model.ModelBox;
import net.thevpc.gaming.atom.model.ModelPoint;
import net.thevpc.gaming.atom.model.ModelVector;
import net.thevpc.gaming.atom.model.Sprite;
import net.thevpc.gaming.atom.model.Tile;

/** Axis-separated platform movement: walls stop X, floors and ceilings stop Y. */
public class PrinceMovementTask implements MotionSpriteMainTask {
    private static final double GRAVITY = 0.025;
    private static final double MAX_FALL = 0.34;
    private static final double EPS = 0.0001;

    @Override
    public boolean nextFrame(SceneEngine engine, Sprite sprite) {
        Prince prince = (Prince) sprite;
        if (climb(engine, prince)) return true;
        ModelPoint pos = prince.getLocation();
        double x = pos.getX();
        double y = pos.getY();
        double w = prince.getWidth();
        double h = prince.getHeight();
        ModelVector velocity = prince.getVelocity();
        double vx = approach(velocity.getX(), prince.getHorizontalInput() * Prince.MOVE_SPEED,
                prince.isGrounded() ? 0.04 : 0.03);
        double nextX = Math.max(0, Math.min(engine.getModel().getSize().getWidth() - w, x + vx));
        pushJars(engine, prince, x, y, w, h, nextX);
        double rampY = stairSurface(engine, nextX + w / 2);
        double oldRampY = stairSurface(engine, x + w / 2);
        // Follow the slope only when the feet were already standing on it.
        if (velocity.getY() >= 0 && !Double.isNaN(oldRampY)
                && !Double.isNaN(rampY) && y < oldRampY - EPS
                && Math.abs(y + h - oldRampY) <= MAX_FALL) {
            y = rampY - h;
        }
        for (ModelBox wall : obstacles(engine, prince)) {
            if (y + h <= wall.getMinY() + EPS || y >= wall.getMaxY() - EPS) continue;
            if (!Double.isNaN(rampY) && Math.abs((y + h) - rampY) <= 0.3
                    && wall.getMinY() <= rampY && wall.getMinY() >= rampY - 0.25) continue;
            if (vx > 0 && x < wall.getMinX() && nextX + w > wall.getMinX())
                nextX = Math.min(nextX, wall.getMinX() - w);
            if (vx < 0 && x + w > wall.getMaxX() && nextX < wall.getMaxX())
                nextX = Math.max(nextX, wall.getMaxX());
        }
        if (Math.abs(nextX - (x + vx)) > EPS) vx = 0;

        boolean supported = velocity.getY() >= 0 && isSupported(engine, prince, nextX, y);
        double vy = supported ? 0 : Math.min(MAX_FALL, velocity.getY() + GRAVITY);
        double nextY = Math.max(0, Math.min(engine.getModel().getSize().getHeight() - h, y + vy));
        if (nextY != y + vy) vy = 0;
        for (ModelBox wall : obstacles(engine, prince)) {
            boolean overlapsX = nextX < wall.getMaxX() - EPS && nextX + w > wall.getMinX() + EPS;
            if (!overlapsX) continue;
            double centerX = nextX + w / 2;
            boolean centerOverWall = centerX > wall.getMinX() + EPS
                    && centerX < wall.getMaxX() - EPS
                    || isJoinedTileSeam(engine, prince, wall, centerX);
            boolean nearRampJoin = !Double.isNaN(rampY)
                    && wall.getMinY() >= rampY - 0.25
                    && wall.getMinY() <= rampY + EPS;
            boolean entersTop = !nearRampJoin && vy >= 0 && y < wall.getMinY() - EPS
                    && (y + h <= wall.getMinY() + EPS
                        || centerOverWall && y + h <= wall.getMinY() + MAX_FALL + EPS)
                    && nextY + h > wall.getMinY();
            boolean entersBottom = vy < 0 && y >= wall.getMaxY() - EPS
                    && nextY < wall.getMaxY();
            if (!entersTop && !entersBottom) continue;
            if (entersBottom) {
                // A head hit always slides along the underside, including at
                // a tile corner; it must not be resolved as a side wall.
                nextY = Math.max(nextY, wall.getMaxY());
                continue;
            }
            if (centerOverWall) {
                if (entersTop) {
                    nextY = Math.min(nextY, wall.getMinY() - h);
                    vy = 0;
                    supported = true;
                }
            } else if (Math.abs(y + h - wall.getMinY()) <= 0.001
                    && x + w / 2 >= wall.getMinX() - EPS
                    && x + w / 2 <= wall.getMaxX() + EPS) {
                // Walking off an edge is allowed once the feet center leaves it.
                continue;
            } else if (centerX <= wall.getMinX() + EPS) {
                // A glancing corner hit has no foot support. Resolve its side
                // instead of allowing the sprite to descend inside the wall.
                nextX = Math.min(nextX, wall.getMinX() - w);
                vx = 0;
            } else {
                nextX = Math.max(nextX, wall.getMaxX());
                vx = 0;
            }
        }
        // Resolve crossings of both faces of each solid stair.
        for (Sprite sceneSprite : engine.getSprites()) {
            if (!(sceneSprite instanceof Stair)) continue;
            Stair stair = (Stair) sceneSprite;
            double centerX = nextX + w / 2;
            double minX = stair.getLocation().getX();
            double maxX = minX + stair.getWidth();
            if (centerX < minX - EPS || centerX > maxX + EPS) continue;
            double surface = stair.surfaceY(centerX);
            if (vy >= 0 && y < surface - EPS
                    && y + h <= surface + MAX_FALL + EPS
                    && nextY + h >= surface - EPS) {
                nextY = surface - h;
                vy = 0;
                supported = true;
            } else if (vy < 0 && y >= stair.getLocation().getY() + stair.getHeight() - EPS
                    && nextY <= stair.getLocation().getY() + stair.getHeight() + EPS) {
                nextY = stair.getLocation().getY() + stair.getHeight();
            }
        }
        prince.setLocation(new ModelPoint(nextX, nextY, pos.getZ()));
        prince.setVelocity(ModelVector.newCartesien(vx, vy));
        prince.setGrounded(supported || isSupported(engine, prince, nextX, nextY) && vy >= 0);
        return true;
    }

    public static boolean isSupported(SceneEngine engine, Prince prince) {
        return isSupported(engine, prince, prince.getLocation().getX(), prince.getLocation().getY());
    }

    private static boolean isSupported(SceneEngine engine, Prince prince, double x, double y) {
        double bottom = y + prince.getHeight();
        if (Math.abs(bottom - engine.getModel().getSize().getHeight()) <= 0.001) return true;
        double centerX = x + prince.getWidth() / 2;
        double rampY = stairSurface(engine, centerX);
        if (!Double.isNaN(rampY) && Math.abs(bottom - rampY) <= 0.04) return true;
        for (ModelBox wall : obstacles(engine, prince)) {
            if (Math.abs(bottom - wall.getMinY()) <= 0.001
                    && centerX >= wall.getMinX() - EPS
                    && centerX <= wall.getMaxX() + EPS) return true;
        }
        return false;
    }

    private static boolean isJoinedTileSeam(SceneEngine engine, Prince prince,
                                            ModelBox wall, double centerX) {
        if (Math.abs(centerX - wall.getMinX()) > EPS
                && Math.abs(centerX - wall.getMaxX()) > EPS) return false;
        for (ModelBox neighbor : obstacles(engine, prince)) {
            if (neighbor == wall || Math.abs(neighbor.getMinY() - wall.getMinY()) > EPS) continue;
            if (Math.abs(centerX - wall.getMinX()) <= EPS
                    && Math.abs(neighbor.getMaxX() - centerX) <= EPS) return true;
            if (Math.abs(centerX - wall.getMaxX()) <= EPS
                    && Math.abs(neighbor.getMinX() - centerX) <= EPS) return true;
        }
        return false;
    }

    private static double stairSurface(SceneEngine engine, double centerX) {
        for (Sprite sprite : engine.getSprites()) {
            if (sprite instanceof Stair) {
                Stair stair = (Stair) sprite;
                double end = stair.getLocation().getX() + stair.getWidth();
                if (centerX > end && centerX <= end + 0.5) return stair.getLocation().getY();
                if (centerX >= stair.getLocation().getX()
                        && centerX <= stair.getLocation().getX() + stair.getWidth())
                    return stair.surfaceY(centerX);
            }
        }
        return Double.NaN;
    }

    private boolean climb(SceneEngine engine, Prince prince) {
        if (prince.getVerticalInput() == 0) {
            prince.setLadderEntryBlocked(false);
        } else if (!prince.isClimbing() && (Math.abs(prince.getVelocity().getY()) > EPS
                || !isSupported(engine, prince))) {
            prince.setLadderEntryBlocked(true);
        }
        Ladder ladder = null;
        double center = prince.getLocation().getX() + prince.getWidth() / 2;
        for (Sprite sprite : engine.getSprites()) {
            if (sprite instanceof Ladder) {
                Ladder candidate = (Ladder) sprite;
                if (Math.abs(center - (candidate.getLocation().getX() + candidate.getWidth() / 2)) <= 0.65
                        && prince.getLocation().getY() + prince.getHeight() >= candidate.getLocation().getY()
                        && prince.getLocation().getY() <= candidate.getLocation().getY() + candidate.getHeight()) {
                    ladder = candidate;
                    break;
                }
            }
        }
        if (ladder == null) {
            prince.setClimbing(false);
            return false;
        }
        double y = prince.getLocation().getY();
        if (prince.isClimbing() && prince.getHorizontalInput() != 0) {
            for (double landing : new double[]{6, 10, 13}) {
                if (Math.abs(y - landing) <= 0.13) {
                    prince.setLocation(new ModelPoint(prince.getLocation().getX(), landing));
                    prince.setClimbing(false);
                    prince.setGrounded(true);
                    return false;
                }
            }
        }
        // A ladder is entered from a supported stance, not by touching it
        // during a jump. Once climbing, Up/Down can continue to control it.
        if (!prince.isClimbing() && (prince.getVerticalInput() == 0
                || prince.isLadderEntryBlocked()
                || !isSupported(engine, prince) || Math.abs(prince.getVelocity().getY()) > EPS)) return false;
        prince.setClimbing(true);
        double x = ladder.getLocation().getX() + (ladder.getWidth() - prince.getWidth()) / 2;
        double top = ladder.getLocation().getY() - prince.getHeight();
        double bottom = ladder.getLocation().getY() + ladder.getHeight() - prince.getHeight();
        y = Math.max(top, Math.min(bottom, y + prince.getVerticalInput() * 0.11));
        prince.setLocation(new ModelPoint(x, y));
        prince.setVelocity(ModelVector.newCartesien(0, 0));
        prince.setGrounded(false);
        return true;
    }

    private void pushJars(SceneEngine engine, Prince prince, double x, double y,
                          double w, double h, double nextX) {
        double dx = nextX - x;
        if (dx == 0) return;
        for (Sprite sprite : engine.getSprites()) {
            if (!(sprite instanceof Jar)) continue;
            Jar jar = (Jar) sprite;
            ModelBox box = jar.getBounds();
            if (y + h <= box.getMinY() || y >= box.getMaxY()) continue;
            if (dx > 0 && x + w > box.getMinX() + EPS) continue;
            if (dx < 0 && x < box.getMaxX() - EPS) continue;
            double shift = dx > 0 ? nextX + w - box.getMinX() : nextX - box.getMaxX();
            if ((dx > 0 && shift <= 0) || (dx < 0 && shift >= 0)) continue;
            double targetX = box.getX() + shift;
            if (targetX < 0 || targetX + box.getWidth() > engine.getModel().getSize().getWidth()) continue;
            double targetY = box.getY();
            double targetCenter = targetX + box.getWidth() / 2;
            double stairY = stairSurface(engine, targetCenter);
            if (!Double.isNaN(stairY) && stairY <= box.getMaxY() + EPS
                    && box.getMaxY() - stairY <= 0.2) {
                targetY = stairY - box.getHeight();
            }
            boolean blocked = false;
            for (ModelBox wall : obstacles(engine, prince)) {
                if (wall == box) continue;
                boolean rampJoinsPlatform = !Double.isNaN(stairY)
                        && wall.getMinY() >= stairY - 0.25
                        && wall.getMinY() <= stairY + EPS;
                if (rampJoinsPlatform) continue;
                if (wall.getMinX() < targetX + box.getWidth() - EPS
                        && wall.getMaxX() > targetX + EPS
                        && wall.getMinY() < targetY + box.getHeight() - EPS
                        && wall.getMaxY() > targetY + EPS) {
                    blocked = true;
                    break;
                }
            }
            if (!blocked) jar.setLocation(new ModelPoint(targetX, targetY));
        }
    }

    private static java.util.List<ModelBox> obstacles(SceneEngine engine, Prince prince) {
        java.util.List<ModelBox> walls = new java.util.ArrayList<>();
        for (Tile tile : engine.getObstacleTiles()) walls.add(tile.getBounds());
        for (Sprite sprite : engine.getSprites()) {
            if (sprite != prince && !sprite.isCrossable()) walls.add(sprite.getBounds());
        }
        return walls;
    }

    private static double approach(double value, double target, double step) {
        return value < target ? Math.min(value + step, target) : Math.max(value - step, target);
    }
}
