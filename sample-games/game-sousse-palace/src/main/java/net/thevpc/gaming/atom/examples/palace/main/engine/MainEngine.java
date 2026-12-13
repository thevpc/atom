/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package net.thevpc.gaming.atom.examples.palace.main.engine;

import net.thevpc.gaming.atom.examples.palace.main.model.Jar;
import net.thevpc.gaming.atom.examples.palace.main.model.Stair;
import net.thevpc.gaming.atom.examples.palace.main.model.Ladder;
import net.thevpc.gaming.atom.annotations.AtomSceneEngine;
import net.thevpc.gaming.atom.engine.DefaultSceneEngine;
import net.thevpc.gaming.atom.model.*;
import net.thevpc.gaming.atom.examples.palace.main.model.Prince;


/**
 *
 * @author Taha Ben Salah
 */

@AtomSceneEngine(id = "main",fps = 25)
public final class MainEngine extends DefaultSceneEngine {

    private static final CellDef PLATFORM = new CellDef(4, Tile.WALL_BOX, null);

    public MainEngine() {
        setModel(new DefaultSceneEngineModel(16, 16));
        setRowWall(0, 15, 16);
        setRowWall(0, 13, 5);
        setRowWall(8, 12, 8);
        setRowWall(10, 8, 6);
        Player player = addPlayer();
        addSprite(new Prince()
                .setPlayerId(player.getId())
                .setLocation(new ModelPoint(2, 11))
                .setMainTask(new PrinceMovementTask())
        );
        addSprite(new Jar()
                .setLocation(new ModelPoint(4.5, 12.2))
                .setMainTask(new JarMovementTask()));
        addSprite(new Stair().setLocation(new ModelPoint(5, 12)));
        addSprite(new Ladder().setLocation(new ModelPoint(12, 8)));
        hold();
    }

    public void jumpUp() {
        jump();
    }

    public void jumpLeft() {
        moveLeft();
        jump();
    }

    public void jumpRight() {
        moveRight();
        jump();
    }

    public void climb(int direction) {
        Prince prince = findSprite(Prince.class);
        if (prince != null) prince.setVerticalInput(direction);
    }

    public void hold() {
        Prince prince = findSprite(Prince.class);
        if (prince != null) prince.setHorizontalInput(0);
    }

    public void moveLeft() {
        Prince prince = findSprite(Prince.class);
        if (prince != null) {
            prince.setHorizontalInput(-1);
            prince.setFacingLeft(true);
        }
    }

    public void moveRight() {
        Prince prince = findSprite(Prince.class);
        if (prince != null) {
            prince.setHorizontalInput(1);
            prince.setFacingLeft(false);
        }
    }

    private void jump() {
        Prince prince = findSprite(Prince.class);
        if (prince != null && !prince.isClimbing() && prince.getVelocity().getY() >= 0
                && PrinceMovementTask.isSupported(this, prince)) {
            prince.setGrounded(false);
            prince.setVelocity(ModelVector.newCartesien(prince.getVelocity().getX(), -Prince.JUMP_SPEED));
        }
    }

    private void setRowWall(int col, int row, int columnsCount) {
        final Tile[][] tiles = getModel().getTileMatrix();
        for (int i = 0; i < columnsCount; i++) {
            setWall(tiles[row][col + i]);
        }
    }

    private void setWall(Tile t) {
        ((DefaultSceneEngineModel) getModel()).setCellDef(PLATFORM, t.getColumn(), t.getRow());
        t.setWalls(Tile.WALL_BOX);
        t.setKind(4);
    }
}
