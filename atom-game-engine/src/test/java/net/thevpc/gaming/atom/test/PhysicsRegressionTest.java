package net.thevpc.gaming.atom.test;

import net.thevpc.gaming.atom.engine.DefaultSceneEngine;
import net.thevpc.gaming.atom.engine.collisiontasks.BorderCollision;
import net.thevpc.gaming.atom.engine.collisiontasks.Collision;
import net.thevpc.gaming.atom.engine.collisiontasks.DiscreteSceneCollisionManager;
import net.thevpc.gaming.atom.model.DefaultSceneEngineModel;
import net.thevpc.gaming.atom.model.ModelPoint;
import java.util.List;
import net.thevpc.gaming.atom.extension.physics.PhysicsExtension;
import net.thevpc.gaming.atom.model.DefaultSprite;
import net.thevpc.gaming.atom.model.ModelVector;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PhysicsRegressionTest {
    @Test
    public void gravityIsAppliedOncePerFrame() {
        DefaultSceneEngine engine = new DefaultSceneEngine("physics-test");
        DefaultSprite sprite = new DefaultSprite();
        sprite.setVelocity(ModelVector.newCartesien(0, 0));
        engine.addSprite(sprite);
        new PhysicsExtension(0.02).nextFrame(engine);
        assertEquals(0.02, sprite.getVelocity().getY(), 0.00001);
    }

    @Test
    public void horizontalBordersHaveCorrectSides() {
        DefaultSceneEngine engine = new DefaultSceneEngine("border-test");
        engine.setModel(new DefaultSceneEngineModel(10, 10));
        DefaultSprite sprite = new DefaultSprite();
        sprite.setLocation(new ModelPoint(1, 4));
        engine.addSprite(sprite);
        DiscreteSceneCollisionManager manager = new DiscreteSceneCollisionManager();
        List<Collision> west = manager.detectCollisions(engine, sprite,
                new ModelPoint(1, 4), new ModelPoint(-0.5, 4), true, false, false);
        List<Collision> east = manager.detectCollisions(engine, sprite,
                new ModelPoint(8, 4), new ModelPoint(10, 4), true, false, false);
        assertEquals(true, ((BorderCollision) west.get(0)).getBorderCollisionSides().isWest());
        assertEquals(true, ((BorderCollision) east.get(0)).getBorderCollisionSides().isEast());
    }

    @Test
    public void cartesianVectorRetainsAltitude() {
        assertEquals(3, ModelVector.newCartesien(1, 2, 3).getZ());
    }
}
