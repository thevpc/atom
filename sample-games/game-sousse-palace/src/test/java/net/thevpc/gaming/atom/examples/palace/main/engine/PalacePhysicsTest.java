package net.thevpc.gaming.atom.examples.palace.main.engine;

import net.thevpc.gaming.atom.examples.palace.main.model.Prince;
import net.thevpc.gaming.atom.examples.palace.main.model.Jar;
import net.thevpc.gaming.atom.model.DefaultSceneEngineModel;
import net.thevpc.gaming.atom.model.ModelPoint;
import net.thevpc.gaming.atom.model.ModelVector;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PalacePhysicsTest {
    private final PrinceMovementTask movement = new PrinceMovementTask();

    private void frames(MainEngine engine, Prince prince, int count) {
        for (int i = 0; i < count; i++) {
            movement.nextFrame(engine, prince);
            new JarMovementTask().nextFrame(engine, engine.findSprite(Jar.class));
        }
    }

    @Test
    public void visiblePlatformSupportsLandingAndSingleJump() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        DefaultSceneEngineModel model = (DefaultSceneEngineModel) engine.getModel();
        assertEquals(4, model.getCellDef(2, 13).getType());
        assertTrue(model.getTileMatrix()[13][2].getWalls() != 0);
        frames(engine, prince, 70);
        assertEquals(11, prince.getLocation().getY(), 0.001);
        assertTrue(prince.isGrounded());
        frames(engine, prince, 30);
        assertTrue(prince.isGrounded());
        engine.jumpUp();
        double first = prince.getVelocity().getY();
        assertTrue(first < 0);
        engine.jumpUp();
        assertEquals(first, prince.getVelocity().getY(), 0.00001);
    }

    @Test
    public void ceilingStopsRiseButAllowsHorizontalSlide() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        prince.setLocation(new ModelPoint(8, 13));
        prince.setVelocity(ModelVector.newCartesien(0, -0.3));
        engine.moveRight();
        frames(engine, prince, 1);
        assertEquals(13, prince.getLocation().getY(), 0.001);
        assertTrue(prince.getLocation().getX() > 8);
    }

    @Test
    public void headHitSlidesAlongCeilingUntilJumpApex() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        prince.setLocation(new ModelPoint(8, 13));
        engine.jumpRight();
        double previousX = prince.getLocation().getX();
        for (int i = 0; i < 6; i++) {
            frames(engine, prince, 1);
            assertEquals(13, prince.getLocation().getY(), 0.001);
            assertTrue(prince.getLocation().getX() > previousX);
            assertTrue(prince.getVelocity().getY() < 0,
                    "Ceiling contact canceled the remaining jump at frame " + i);
            previousX = prince.getLocation().getX();
        }
        frames(engine, prince, 20);
        assertEquals(13, prince.getLocation().getY(), 0.001);
        assertTrue(prince.isGrounded());
    }

    @Test
    public void ceilingCornerDoesNotPauseSidewaysJump() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        prince.setLocation(new ModelPoint(7.15, 13));
        engine.jumpRight();
        double previousX = prince.getLocation().getX();
        for (int i = 0; i < 12; i++) {
            frames(engine, prince, 1);
            assertTrue(prince.getLocation().getX() > previousX + 0.001,
                    "Horizontal slide paused at ceiling corner on frame " + i);
            previousX = prince.getLocation().getX();
        }
        assertTrue(prince.getLocation().getX() > 8.5);
    }

    @Test
    public void jumpingAcrossLadderDoesNotStartClimbing() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        prince.setLocation(new ModelPoint(10.5, 10));
        engine.jumpRight();
        engine.climb(-1);
        for (int i = 0; i < 25; i++) {
            frames(engine, prince, 1);
            assertFalse(prince.isClimbing(), "Ladder captured a jumping Prince");
        }
        assertTrue(prince.getLocation().getX() > 11.5,
                "Jump did not cross ladder: " + prince.getLocation());
    }

    @Test
    public void borderStopsHorizontalMotionButAllowsVerticalMotion() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        prince.setLocation(new ModelPoint(14.95, 5));
        prince.setVelocity(ModelVector.newCartesien(0.12, -0.2));
        engine.moveRight();
        frames(engine, prince, 1);
        assertEquals(15, prince.getLocation().getX(), 0.001);
        assertTrue(prince.getLocation().getY() < 5);
    }

    @Test
    public void fallBeginsWhenCenterPassesPlatformEdge() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        prince.setLocation(new ModelPoint(9.6, 6));
        prince.setVelocity(ModelVector.newCartesien(0, 0));
        engine.moveLeft();
        frames(engine, prince, 5);
        assertTrue(prince.getLocation().getX() > 9);
        assertTrue(prince.getLocation().getY() > 6);
    }

    @Test
    public void glancingElevatedPlatformCornerPushesSideways() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        // The Prince overlaps the right platform's left edge by half a tile,
        // but its feet center has not reached the platform.
        prince.setLocation(new ModelPoint(9.5, 5.9));
        prince.setVelocity(ModelVector.newCartesien(0, 0.2));
        frames(engine, prince, 1);
        assertTrue(prince.getLocation().getX() <= 9.001,
                "Corner overlap was not pushed out sideways: " + prince.getLocation());
        assertTrue(prince.getLocation().getY() > 5.9,
                "Side hit incorrectly stopped the fall");
    }

    @Test
    public void jumpingTowardElevatedPlatformBlocksSideUntilAboveIt() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        prince.setLocation(new ModelPoint(9, 6.5));
        prince.setVelocity(ModelVector.newCartesien(0, -0.3));
        engine.moveRight();
        frames(engine, prince, 2);
        assertTrue(prince.getLocation().getX() <= 9.001,
                "Prince passed through elevated platform side");
        assertTrue(prince.getLocation().getY() < 6.5,
                "Side hit stopped vertical jump motion");
    }

    @Test
    public void releasingDirectionDoesNotCancelJump() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        prince.setLocation(new ModelPoint(2, 11));
        engine.jumpLeft();
        assertTrue(prince.getVelocity().getY() < 0);
        frames(engine, prince, 2);
        engine.hold();
        double y = prince.getLocation().getY();
        frames(engine, prince, 2);
        assertTrue(prince.getLocation().getY() < y);
        assertTrue(prince.getVelocity().getX() <= 0);
    }
    @Test
    public void jarCanBePushedAndJumpedOver() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        Jar jar = engine.findSprite(Jar.class);
        double originalJarX = jar.getLocation().getX();
        engine.moveRight();
        frames(engine, prince, 25);
        assertTrue(jar.getLocation().getX() > originalJarX + 0.1,
                "Prince did not push the jar");
        assertTrue(prince.getLocation().getX() > 2.5);

        engine = new MainEngine();
        prince = engine.findSprite(Prince.class);
        jar = engine.findSprite(Jar.class);
        engine.jumpRight();
        frames(engine, prince, 28);
        assertTrue(prince.getLocation().getX() > jar.getLocation().getX() + jar.getWidth(),
                "Prince could not jump past the jar");
    }

    @Test
    public void stairsConnectLowerAndUpperPlatforms() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        engine.findSprite(Jar.class).setLocation(new ModelPoint(1, 12.2));
        prince.setLocation(new ModelPoint(4, 11));
        engine.moveRight();
        frames(engine, prince, 15);
        assertTrue(prince.getLocation().getY() < 11,
                "Prince did not rise with the stair surface");
        frames(engine, prince, 35);
        assertTrue(prince.getLocation().getX() > 8);
        assertEquals(10, prince.getLocation().getY(), 0.1);
        engine.moveLeft();
        frames(engine, prince, 60);
        assertTrue(prince.getLocation().getX() < 5);
        assertEquals(11, prince.getLocation().getY(), 0.1);
    }

    @Test
    public void pushingJarOntoStairsKeepsBothBodiesOnTheUpperRoute() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        Jar jar = engine.findSprite(Jar.class);
        engine.moveRight();
        frames(engine, prince, 40);
        assertTrue(jar.getLocation().getX() > 5.5, "Jar never reached the stairs");
        assertTrue(jar.getLocation().getY() + jar.getHeight() < 12.85,
                "Jar fell through the stair surface: " + jar.getLocation());
        assertTrue(prince.getLocation().getY() + prince.getHeight() < 12.85,
                "Prince fell through the stair surface: " + prince.getLocation());
        frames(engine, prince, 25);
        assertTrue(jar.getLocation().getY() + jar.getHeight() <= 12.01,
                "Jar did not reach the upper platform: " + jar.getLocation());
        assertTrue(prince.getLocation().getY() + prince.getHeight() <= 12.01,
                "Prince did not reach the upper platform: " + prince.getLocation());
    }

    @Test
    public void movingRightNeverFallsThroughStartingBricksOrStairs() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        engine.moveRight();
        for (int frame = 0; frame < 55; frame++) {
            frames(engine, prince, 1);
            double center = prince.getLocation().getX() + prince.getWidth() / 2;
            double feet = prince.getLocation().getY() + prince.getHeight();
            if (center < 5) {
                assertEquals(13, feet, 0.02, "Lost starting brick support at frame " + frame);
            } else if (center <= 8) {
                double stairSurface = 13 - (center - 5) / 3;
                assertEquals(stairSurface, feet, 0.08,
                        "Passed through the stairs at frame " + frame);
            } else {
                assertEquals(12, feet, 0.02, "Lost upper brick support at frame " + frame);
            }
        }
    }

    @Test
    public void smallOverlapWithBrickRecoversSupportInsteadOfFallingThrough() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        prince.setLocation(new ModelPoint(2, 11.12));
        prince.setVelocity(ModelVector.newCartesien(0.16, 0.1));
        engine.moveRight();
        frames(engine, prince, 5);
        assertEquals(11, prince.getLocation().getY(), 0.001);
        assertTrue(prince.isGrounded());
    }

    @Test
    public void fallingJumpLandsOnStairSurface() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        prince.setLocation(new ModelPoint(6, 9));
        prince.setVelocity(ModelVector.newCartesien(0, 0.34));
        frames(engine, prince, 20);
        assertEquals(12.5, prince.getLocation().getY() + prince.getHeight(), 0.05);
        assertTrue(prince.isGrounded());
    }

    @Test
    public void risingJumpHitsStairUnderside() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        prince.setLocation(new ModelPoint(6, 13.2));
        prince.setVelocity(ModelVector.newCartesien(0, -0.35));
        frames(engine, prince, 1);
        assertEquals(13, prince.getLocation().getY(), 0.001);
        assertTrue(prince.getVelocity().getY() < 0);
    }

    @Test
    public void ladderClimbsUpAndDownThroughPlatforms() {
        MainEngine engine = new MainEngine();
        Prince prince = engine.findSprite(Prince.class);
        prince.setLocation(new ModelPoint(12, 10));
        engine.climb(-1);
        frames(engine, prince, 40);
        assertEquals(6, prince.getLocation().getY(), 0.01);
        engine.climb(1);
        frames(engine, prince, 30);
        assertTrue(prince.getLocation().getY() > 8);
        frames(engine, prince, 40);
        assertEquals(13, prince.getLocation().getY(), 0.01);
    }
}
