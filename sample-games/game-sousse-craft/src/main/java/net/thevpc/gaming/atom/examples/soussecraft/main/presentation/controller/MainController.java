/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package net.thevpc.gaming.atom.examples.soussecraft.main.presentation.controller;

import java.awt.Rectangle;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.thevpc.gaming.atom.model.Sprite;
import net.thevpc.gaming.atom.model.Tile;
import net.thevpc.gaming.atom.model.ViewPoint;
import net.thevpc.gaming.atom.presentation.Scene;
import net.thevpc.gaming.atom.presentation.SceneController;
import net.thevpc.gaming.atom.presentation.SceneKeyEvent;
import net.thevpc.gaming.atom.presentation.SceneMouseEvent;
import net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngine;
import net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineServer;
import net.thevpc.gaming.atom.examples.soussecraft.main.model.GamePhase;
import net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker;
import net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.layers.CraftHudLayer;

/**
 *
 * @author Taha Ben Salah (taha.bensalah@gmail.com)
 */
public class MainController implements SceneController {

    private Point dragStart;
    private Point dragEnd;
    private boolean dragging;
    private boolean suppressClick;
    private net.thevpc.gaming.atom.model.ModelPoint hoverPoint;

    public MainController() {
    }

    public net.thevpc.gaming.atom.model.ModelPoint getHoverPoint() {
        return hoverPoint;
    }

    @Override
    public void mouseMoved(SceneMouseEvent e) {
        hoverPoint = e.getViewY() < CraftHudLayer.top(e.getScene()) ? e.getPoint() : null;
    }

    public Rectangle getSelectionRectangle() {
        if (!dragging || dragStart == null || dragEnd == null) return null;
        return new Rectangle(Math.min(dragStart.x, dragEnd.x), Math.min(dragStart.y, dragEnd.y),
                Math.abs(dragStart.x - dragEnd.x), Math.abs(dragStart.y - dragEnd.y));
    }

    @Override
    public void mousePressed(SceneMouseEvent e) {
        suppressClick = false;
        hoverPoint = e.getViewY() < CraftHudLayer.top(e.getScene()) ? e.getPoint() : null;
        if (e.isLeftMouseButton() && e.getViewY() < CraftHudLayer.top(e.getScene())) {
            dragStart = new Point(e.getViewX(), e.getViewY());
            dragEnd = dragStart;
            dragging = false;
        }
    }

    @Override
    public void mouseDragged(SceneMouseEvent e) {
        if (dragStart == null) return;
        dragEnd = new Point(e.getViewX(), Math.min(e.getViewY(), CraftHudLayer.top(e.getScene()) - 1));
        if (dragStart.distance(dragEnd) >= 5) dragging = true;
    }

    @Override
    public void mouseReleased(SceneMouseEvent e) {
        if (dragStart == null) return;
        if (dragging) {
            dragEnd = new Point(e.getViewX(), Math.min(e.getViewY(), CraftHudLayer.top(e.getScene()) - 1));
            selectInRectangle(e);
            suppressClick = true;
        }
        dragStart = null;
        dragEnd = null;
        dragging = false;
    }

    private void selectInRectangle(SceneMouseEvent e) {
        if (e.getPlayerId() <= 0) return;
        Rectangle area = getSelectionRectangle();
        if (area == null) return;
        MainEngine engine = e.getScene().getSceneEngine();
        List<Sprite> workers = new ArrayList<>();
        for (Sprite sprite : engine.getSprites()) {
            if (sprite instanceof Worker && sprite.isOwnedByPlayer(e.getPlayerId())
                    && area.intersects(e.getScene().getSpriteView(sprite).getShape(sprite, e.getScene()).getBounds())) {
                workers.add(sprite);
            }
        }
        workers.sort(Comparator.comparingInt(Sprite::getId));
        if (workers.isEmpty()) {
            engine.selectTile(e.getPlayerId(), e.getPoint(), -1);
        } else {
            boolean append = e.isControlDown();
            for (Sprite sprite : workers) {
                engine.selectSprite(e.getPlayerId(), sprite.getLocation(), sprite.getId(), append);
                append = true;
            }
        }
    }

    @Override
    public void keyPressed(SceneKeyEvent e) {
        Scene scene = e.getScene();
        MainEngine engine = scene.getSceneEngine();
        GamePhase phase = engine.getGamePhase();
        if (phase == null) return;
        switch (phase) {
            case CONNECTING: {
                break;
            }
            case STARING: {
                if (engine instanceof MainEngineServer) {
                    switch (e.getKeyCode()) {
                        case SPACE: {
                            ((MainEngineServer) engine).startGame();
                            break;
                        }
                    }
                }
                break;
            }
            case STARTED: {
                int w = scene.getTileSize().getWidth();
                int h = scene.getTileSize().getHeight();
                switch (e.getKeyCode()) {
                    case C: {
                        if (engine instanceof MainEngineServer && e.getPlayerId() > 0) {
                            ((MainEngineServer) engine).buildCommandCenter(e.getPlayerId());
                        }
                        break;
                    }
                    case LEFT: {
                        scene.getCamera().moveBy(new ViewPoint(-w, 0));
                        break;
                    }
                    case RIGHT: {
                        scene.getCamera().moveBy(new ViewPoint(w, 0));
                        break;
                    }
                    case UP: {
                        scene.getCamera().moveBy(new ViewPoint(0, -h));
                        break;
                    }
                    case DOWN: {
                        scene.getCamera().moveBy(new ViewPoint(0, h));
                        break;
                    }
                }
            }
        }
    }

    @Override
    public void mouseClicked(SceneMouseEvent e) {
        if (suppressClick) {
            suppressClick = false;
            return;
        }
        MainEngine mainScene = e.getScene().getSceneEngine();
        if (e.isLeftMouseButton() && CraftHudLayer.buildButton(e.getScene())
                .contains(e.getViewX(), e.getViewY())) {
            if (mainScene instanceof MainEngineServer && e.getPlayerId() > 0) {
                ((MainEngineServer) mainScene).buildCommandCenter(e.getPlayerId());
            }
            return;
        }
        if (e.getViewY() >= CraftHudLayer.top(e.getScene())) return;
        GamePhase phase = mainScene.getGamePhase();
        if (phase == GamePhase.STARTED) {
            Object object = e.getObject();
            if (e.isLeftMouseButton() && mainScene instanceof MainEngineServer
                    && ((MainEngineServer) mainScene).isPlacingCommandCenter(e.getPlayerId())) {
                ((MainEngineServer) mainScene).placeCommandCenter(e.getPlayerId(), e.getPoint());
                return;
            }
            if (object == null) object = e.getScene().findTile(e.getPoint());
            if (e.isLeftMouseButton()) {
                if (object instanceof Sprite) {
                    Sprite sprite = (Sprite) object;
                    mainScene.selectSprite(e.getPlayerId(), e.getPoint(), sprite == null ? null : sprite.getId(), e.isControlDown());
                } else if (object instanceof Tile) {
                    mainScene.selectTile(e.getPlayerId(), e.getPoint(), ((Tile) object).getId());
                }
            } else if (e.isRightMouseButton()) {
                if (object instanceof Sprite) {
                    Sprite sprite = (Sprite) object;
                    mainScene.moveSelectionToSprite(e.getPlayerId(), e.getPoint(), sprite == null ? null : sprite.getId());
                } else if (object instanceof Tile) {
                    mainScene.moveSelectionToTile(e.getPlayerId(), e.getPoint(), ((Tile) object).getId());
                }
            }
        }
    }
}
