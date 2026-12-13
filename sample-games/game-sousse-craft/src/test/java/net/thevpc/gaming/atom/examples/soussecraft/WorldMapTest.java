package net.thevpc.gaming.atom.examples.soussecraft;

import net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineLocal;
import net.thevpc.gaming.atom.examples.soussecraft.main.model.WorldMap;
import net.thevpc.gaming.atom.model.DefaultSceneEngineModel;
import net.thevpc.gaming.atom.model.Tile;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class WorldMapTest {
    private net.thevpc.gaming.atom.model.ModelPoint clearBuildPointer(
            MainEngineLocal engine, net.thevpc.gaming.atom.presentation.DefaultScene scene,
            net.thevpc.gaming.atom.model.Sprite worker) {
        net.thevpc.gaming.atom.model.ModelPoint best = null;
        double distance = Double.POSITIVE_INFINITY;
        for (int y = 5; y < 70; y++) for (int x = 5; x < 70; x++) {
            net.thevpc.gaming.atom.model.ModelPoint point = new net.thevpc.gaming.atom.model.ModelPoint(x, y);
            if (!engine.commandCenterPlacement(point).valid) continue;
            net.thevpc.gaming.atom.model.ViewBox screen = scene.getLayoutBox(
                    new net.thevpc.gaming.atom.examples.soussecraft.main.model.etc.GotoLocationIndicator(1, point));
            if (screen.getCenterX() < 20 || screen.getCenterX() > scene.getCamera().getViewPort().getWidth() - 20
                    || screen.getCenterY() < 20 || screen.getCenterY() >
                    net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.layers.CraftHudLayer.top(scene) - 20) continue;
            double d = worker.getLocation().distance(engine.commandCenterPlacement(point).getLocation());
            if (d < distance) { best = point; distance = d; }
        }
        assertNotNull(best, "The visible map must contain a buildable command-center site");
        return best;
    }

    @Test
    public void namedTerrainMapHasExpectedDimensionsAndCollisions() {
        DefaultSceneEngineModel map = WorldMap.load();
        assertEquals(80, map.getSize().getWidth());
        assertEquals(80, map.getSize().getHeight());
        assertEquals(Tile.WALL_BOX, map.getTileMatrix()[0][0].getWalls());
        assertEquals(Tile.NO_WALLS, map.getTileMatrix()[20][10].getWalls());
        assertEquals(Tile.WALL_BOX, map.getTileMatrix()[21][41].getWalls());
        assertEquals(Tile.NO_WALLS, map.getTileMatrix()[38][41].getWalls());
    }

    @Test
    public void localAndNetworkScenesBindToTheirEngines() {
        net.thevpc.gaming.atom.presentation.Game game = net.thevpc.gaming.atom.Atom.createGame();
        assertEquals("mainLocal", game.getScene("mainLocal").getSceneEngine().getId());
        assertTrue(game.getScene("mainLocal").isIsometric());
        assertEquals("mainServer", game.getScene("mainServer").getSceneEngine().getId());
        assertEquals("mainClient", game.getScene("mainClient").getSceneEngine().getId());
    }

    @Test
    public void offlineActivationStartsOnePlayerWithUnits() throws Exception {
        net.thevpc.gaming.atom.presentation.Game game = net.thevpc.gaming.atom.Atom.createGame();
        MainEngineLocal local = (MainEngineLocal) game.getGameEngine().getSceneEngine("mainLocal");
        java.lang.reflect.Method activate = net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineServer.class
                .getDeclaredMethod("sceneActivated");
        activate.setAccessible(true);
        activate.invoke(local);
        assertEquals(1, local.getPlayers().size());
        assertEquals(net.thevpc.gaming.atom.examples.soussecraft.main.model.GamePhase.STARTED,
                local.getGamePhase());
        net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker worker =
                local.findSprite(net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker.class);
        assertNotNull(worker);
        assertEquals(Tile.NO_WALLS, ((DefaultSceneEngineModel) local.getModel()).getTileMatrix()
                [(int) worker.getLocation().getY()][(int) worker.getLocation().getX()].getWalls());
        local.selectSprite(1, worker.getLocation(), worker.getId(), false);
        assertTrue(local.getPlayer(1).getSelection().contains(worker));
        local.moveSelectionToTile(1, new net.thevpc.gaming.atom.model.ModelPoint(28, 36), null);
        assertTrue(worker.getMainTask() instanceof
                net.thevpc.gaming.atom.engine.maintasks.FindPathToPointSpriteMainTask);
        net.thevpc.gaming.atom.model.ModelPoint before = worker.getLocation();
        for (int frame = 0; frame < 12; frame++) worker.getMainTask().nextFrame(local, worker);
        assertTrue(worker.getLocation().distance(before) > 2.0,
                "Worker did not move at a useful pace after a local right-click order");
    }

    @Test
    public void networkSnapshotCreatesPlayersForJoinedClient() {
        net.thevpc.gaming.atom.examples.soussecraft.main.dal.DalModel snapshot =
                new net.thevpc.gaming.atom.examples.soussecraft.main.dal.DalModel();
        snapshot.setPlayersCount(2);
        net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineClient client =
                new net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineClient();
        new net.thevpc.gaming.atom.examples.soussecraft.main.dal.ClienModelUpdater(snapshot)
                .updateModel(client);
        assertNotNull(client.getPlayer(2));
    }

    @Test
    public void welcomeModeArrowsSelectOfflineJoinAndHost() {
        net.thevpc.gaming.atom.presentation.Game game = net.thevpc.gaming.atom.Atom.createGame();
        net.thevpc.gaming.atom.examples.soussecraft.hello.presentation.view.WelcomeScene welcome =
                (net.thevpc.gaming.atom.examples.soussecraft.hello.presentation.view.WelcomeScene) game.getScene("welcome");
        assertEquals(net.thevpc.gaming.atom.examples.soussecraft.hello.model.AppRole.LOCAL_GAME,
                welcome.getSelectedRole());
        net.thevpc.gaming.atom.presentation.SceneKeyEvent down = new net.thevpc.gaming.atom.presentation.SceneKeyEvent(
                welcome, null, -1, 0, 0, net.thevpc.gaming.atom.presentation.KeyCode.DOWN, ' ', 0);
        welcome.getModes().getController().keyPressed(down);
        assertEquals(net.thevpc.gaming.atom.examples.soussecraft.hello.model.AppRole.JOIN_GAME,
                welcome.getSelectedRole());
        net.thevpc.gaming.atom.presentation.SceneKeyEvent up = new net.thevpc.gaming.atom.presentation.SceneKeyEvent(
                welcome, null, -1, 0, 0, net.thevpc.gaming.atom.presentation.KeyCode.UP, ' ', 0);
        welcome.getModes().getController().keyPressed(up);
        assertEquals(net.thevpc.gaming.atom.examples.soussecraft.hello.model.AppRole.LOCAL_GAME,
                welcome.getSelectedRole());
    }

    @Test
    public void startingWorkerHasVisibleScreenBounds() throws Exception {
        net.thevpc.gaming.atom.presentation.Game game = net.thevpc.gaming.atom.Atom.createGame();
        MainEngineLocal local = (MainEngineLocal) game.getGameEngine().getSceneEngine("mainLocal");
        java.lang.reflect.Method activate = net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineServer.class
                .getDeclaredMethod("sceneActivated");
        activate.setAccessible(true);
        activate.invoke(local);
        net.thevpc.gaming.atom.presentation.DefaultScene scene =
                (net.thevpc.gaming.atom.presentation.DefaultScene) game.getScene("mainLocal");
        net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker worker =
                local.findSprite(net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker.class);
        assertNotNull(worker);
        assertTrue(scene.findDisplaySprites().contains(worker));
        net.thevpc.gaming.atom.model.Tile workerTile = scene.findTile(worker.getLocation());
        assertTrue(scene.findDisplayTiles().contains(workerTile),
                "Worker tile is outside the isometric camera view");
        net.thevpc.gaming.atom.model.ViewBox bounds = scene.getLayoutBox(worker);
        java.lang.reflect.Method update = net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.MainScene.class
                .getDeclaredMethod("update");
        update.setAccessible(true);
        update.invoke(scene);
        assertEquals(1, scene.getControlPlayer().getId(), "Local mouse events need a player ID");
        assertTrue(bounds.getWidth() > 0 && bounds.getHeight() > 0);
        assertTrue(scene.isWithinScreen(worker));
        java.awt.Rectangle hit = scene.getSpriteView(worker).getShape(worker, scene).getBounds();
        net.thevpc.gaming.atom.presentation.layers.SpritesInternalLayer spriteLayer =
                new net.thevpc.gaming.atom.presentation.layers.SpritesInternalLayer(
                        new net.thevpc.gaming.atom.model.Sprite[]{worker}, scene);
        java.awt.event.MouseEvent click = new java.awt.event.MouseEvent(new java.awt.Canvas(),
                java.awt.event.MouseEvent.MOUSE_CLICKED, 0, 0,
                hit.x + hit.width / 2, hit.y + hit.height / 2, 1, false,
                java.awt.event.MouseEvent.BUTTON1);
        net.thevpc.gaming.atom.presentation.SceneMouseEvent picked = spriteLayer.mouseClicked(click);
        assertNotNull(picked);
        assertSame(worker, picked.getObject());
        assertEquals(1, picked.getPlayerId());
    }

    @Test
    public void mouseSelectsWorkerAndKeyboardBuildsCommandCenter() throws Exception {
        net.thevpc.gaming.atom.presentation.Game game = net.thevpc.gaming.atom.Atom.createGame();
        MainEngineLocal local = (MainEngineLocal) game.getGameEngine().getSceneEngine("mainLocal");
        java.lang.reflect.Method activate = net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineServer.class
                .getDeclaredMethod("sceneActivated");
        activate.setAccessible(true);
        activate.invoke(local);
        net.thevpc.gaming.atom.presentation.DefaultScene scene =
                (net.thevpc.gaming.atom.presentation.DefaultScene) game.getScene("mainLocal");
        java.lang.reflect.Method update = net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.MainScene.class
                .getDeclaredMethod("update");
        update.setAccessible(true);
        update.invoke(scene);
        net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker worker =
                local.findSprite(net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker.class);
        assertNotNull(worker);
        assertNull(local.findSprite(net.thevpc.gaming.atom.examples.soussecraft.main.model.structures.CommandCenter.class));
        net.thevpc.gaming.atom.examples.soussecraft.main.presentation.controller.MainController controls =
                new net.thevpc.gaming.atom.examples.soussecraft.main.presentation.controller.MainController();
        net.thevpc.gaming.atom.presentation.SceneMouseEvent select = new net.thevpc.gaming.atom.presentation.SceneMouseEvent(
                scene, 1, 0, 0, worker.getLocation().getX(), worker.getLocation().getY(),
                0, 0, 1, false, java.awt.event.MouseEvent.BUTTON1, null, worker);
        controls.mouseClicked(select);
        assertTrue(local.getPlayer(1).getSelection().contains(worker));
        controls.keyPressed(new net.thevpc.gaming.atom.presentation.SceneKeyEvent(
                scene, null, 1, 0, 0, net.thevpc.gaming.atom.presentation.KeyCode.C, 'c', 0));
        assertTrue(worker.getMainTask() instanceof
                net.thevpc.gaming.atom.examples.soussecraft.main.business.tasks.BuildCommandCenterMainTask);
        net.thevpc.gaming.atom.model.ModelPoint site = clearBuildPointer(local, scene, worker);
        net.thevpc.gaming.atom.presentation.SceneMouseEvent place = new net.thevpc.gaming.atom.presentation.SceneMouseEvent(
                scene, 1, 0, 0, site.getX(), site.getY(),
                0, 0, 1, false, java.awt.event.MouseEvent.BUTTON1, null, scene.findTile(site));
        controls.mouseClicked(place);
        assertEquals(local.commandCenterPlacement(site).getLocation(),
                ((net.thevpc.gaming.atom.examples.soussecraft.main.business.tasks.BuildMainTask) worker.getMainTask()).getLocation());
        for (int i = 0; i < 105 && worker.getMainTask() != null; i++) {
            worker.getMainTask().nextFrame(local, worker);
        }
        assertNotNull(local.findSprite(net.thevpc.gaming.atom.examples.soussecraft.main.model.structures.CommandCenter.class));
    }

    @Test
    public void destinationMarkerProjectsAndExpires() throws Exception {
        net.thevpc.gaming.atom.presentation.Game game = net.thevpc.gaming.atom.Atom.createGame();
        net.thevpc.gaming.atom.presentation.DefaultScene scene =
                (net.thevpc.gaming.atom.presentation.DefaultScene) game.getScene("mainLocal");
        net.thevpc.gaming.atom.examples.soussecraft.main.model.etc.GotoLocationIndicator marker =
                new net.thevpc.gaming.atom.examples.soussecraft.main.model.etc.GotoLocationIndicator(
                        1, new net.thevpc.gaming.atom.model.ModelPoint(22, 18));
        net.thevpc.gaming.atom.presentation.LocationIndicatorView view =
                new net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.etc.GotoLocationIndicatorView();
        view.setIsometric(false);
        scene.setSpriteView(net.thevpc.gaming.atom.engine.SpriteFilter.byType(
                net.thevpc.gaming.atom.examples.soussecraft.main.model.etc.GotoLocationIndicator.class), view);
        java.awt.Rectangle markerBounds = view.getShape(marker, scene).getBounds();
        net.thevpc.gaming.atom.model.ViewBox tileBounds = scene.getLayoutBox(marker);
        assertEquals((int) tileBounds.getCenterX(), (int) markerBounds.getCenterX());
        int initialLife = marker.getLife();
        marker.getMainTask().nextFrame(scene.getSceneEngine(), marker);
        assertEquals(initialLife - 1, marker.getLife());
        assertTrue(new net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker().getSpeed() >= 0.3);
    }

    @Test
    public void isometricRightClickPlacesVisibleDestinationAtClickedTile() throws Exception {
        net.thevpc.gaming.atom.presentation.Game game = net.thevpc.gaming.atom.Atom.createGame();
        MainEngineLocal local = (MainEngineLocal) game.getGameEngine().getSceneEngine("mainLocal");
        java.lang.reflect.Method activate = net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineServer.class
                .getDeclaredMethod("sceneActivated");
        activate.setAccessible(true);
        activate.invoke(local);
        net.thevpc.gaming.atom.presentation.DefaultScene scene =
                (net.thevpc.gaming.atom.presentation.DefaultScene) game.getScene("mainLocal");
        java.lang.reflect.Method update = net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.MainScene.class
                .getDeclaredMethod("update");
        update.setAccessible(true);
        update.invoke(scene);
        net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker worker =
                local.findSprite(net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker.class);
        local.selectSprite(1, worker.getLocation(), worker.getId(), false);
        net.thevpc.gaming.atom.examples.soussecraft.main.model.etc.GotoLocationIndicator target =
                new net.thevpc.gaming.atom.examples.soussecraft.main.model.etc.GotoLocationIndicator(
                        1, new net.thevpc.gaming.atom.model.ModelPoint(25, 20));
        net.thevpc.gaming.atom.model.ViewBox targetBounds = scene.getLayoutBox(target);
        net.thevpc.gaming.atom.presentation.layers.EventsDispatcherLayer layer =
                new net.thevpc.gaming.atom.presentation.layers.EventsDispatcherLayer();
        layer.setScene(scene);
        java.awt.event.MouseEvent click = new java.awt.event.MouseEvent(new java.awt.Canvas(),
                java.awt.event.MouseEvent.MOUSE_CLICKED, 0, 0,
                (int) targetBounds.getCenterX(), (int) targetBounds.getCenterY(), 1, false,
                java.awt.event.MouseEvent.BUTTON3);
        net.thevpc.gaming.atom.presentation.SceneMouseEvent event = layer.mouseClicked(click);
        assertEquals(1, event.getPlayerId());
        assertEquals(0, event.getPoint().getZ());
        assertTrue(event.getPoint().distance(target.getLocation()) < 2,
                "Right-click coordinate must inverse-project the isometric map");
        new net.thevpc.gaming.atom.examples.soussecraft.main.presentation.controller.MainController()
                .mouseClicked(event);
        net.thevpc.gaming.atom.examples.soussecraft.main.model.etc.GotoLocationIndicator placed =
                local.findSprite(net.thevpc.gaming.atom.examples.soussecraft.main.model.etc.GotoLocationIndicator.class);
        assertNotNull(placed);
        assertTrue(placed.getLocation().distance(target.getLocation()) < 2);
    }

    @Test
    public void dragSelectsWorkersAndHudButtonStartsConstruction() throws Exception {
        net.thevpc.gaming.atom.presentation.Game game = net.thevpc.gaming.atom.Atom.createGame();
        MainEngineLocal local = (MainEngineLocal) game.getGameEngine().getSceneEngine("mainLocal");
        java.lang.reflect.Method activate = net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineServer.class
                .getDeclaredMethod("sceneActivated");
        activate.setAccessible(true);
        activate.invoke(local);
        net.thevpc.gaming.atom.presentation.DefaultScene scene =
                (net.thevpc.gaming.atom.presentation.DefaultScene) game.getScene("mainLocal");
        java.lang.reflect.Method update = net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.MainScene.class
                .getDeclaredMethod("update");
        update.setAccessible(true);
        update.invoke(scene);
        net.thevpc.gaming.atom.examples.soussecraft.main.presentation.controller.MainController controls =
                new net.thevpc.gaming.atom.examples.soussecraft.main.presentation.controller.MainController();
        java.awt.Rectangle group = null;
        for (net.thevpc.gaming.atom.model.Sprite sprite : local.getSprites()) {
            if (sprite instanceof net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker) {
                java.awt.Rectangle bounds = scene.getSpriteView(sprite).getShape(sprite, scene).getBounds();
                if (group == null) group = new java.awt.Rectangle(bounds);
                else group.add(bounds);
            }
        }
        assertNotNull(group);
        int left = group.x - 5, top = group.y - 5;
        int right = group.x + group.width + 5, bottom = group.y + group.height + 5;
        controls.mousePressed(new net.thevpc.gaming.atom.presentation.SceneMouseEvent(
                scene, 1, 0, 0, 0, 0, left, top, 1, false,
                java.awt.event.MouseEvent.BUTTON1, null, null));
        controls.mouseDragged(new net.thevpc.gaming.atom.presentation.SceneMouseEvent(
                scene, 1, 0, 0, 0, 0, right, bottom, 1, false,
                java.awt.event.MouseEvent.BUTTON1, null, null));
        assertNotNull(controls.getSelectionRectangle());
        controls.mouseReleased(new net.thevpc.gaming.atom.presentation.SceneMouseEvent(
                scene, 1, 0, 0, 0, 0, right, bottom, 1, false,
                java.awt.event.MouseEvent.BUTTON1, null, null));
        assertEquals(4, local.getPlayer(1).getSelection().getSelectedSprites().size());
        java.awt.Rectangle button = net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.layers.CraftHudLayer
                .buildButton(scene);
        controls.mousePressed(new net.thevpc.gaming.atom.presentation.SceneMouseEvent(
                scene, 1, 0, 0, 0, 0, button.x + 10, button.y + 10, 1, false,
                java.awt.event.MouseEvent.BUTTON1, null, null));
        controls.mouseClicked(new net.thevpc.gaming.atom.presentation.SceneMouseEvent(
                scene, 1, 0, 0, 0, 0, button.x + 10, button.y + 10, 1, false,
                java.awt.event.MouseEvent.BUTTON1, null, null));
        long builders = local.getPlayer(1).getSelection().getSelectedSprites().stream()
                .filter(sprite -> sprite.getMainTask() instanceof
                        net.thevpc.gaming.atom.examples.soussecraft.main.business.tasks.BuildCommandCenterMainTask)
                .count();
        assertEquals(1, builders);
    }

    @Test
    public void workerWalkFramesFollowActualDisplacement() throws Exception {
        net.thevpc.gaming.atom.presentation.Game game = net.thevpc.gaming.atom.Atom.createGame();
        MainEngineLocal local = (MainEngineLocal) game.getGameEngine().getSceneEngine("mainLocal");
        java.lang.reflect.Method activate = net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineServer.class
                .getDeclaredMethod("sceneActivated");
        activate.setAccessible(true);
        activate.invoke(local);
        net.thevpc.gaming.atom.presentation.DefaultScene scene =
                (net.thevpc.gaming.atom.presentation.DefaultScene) game.getScene("mainLocal");
        net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker worker =
                local.findSprite(net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker.class);
        net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.units.WorkerView view =
                (net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.units.WorkerView)
                        scene.getSpriteView(worker);
        local.getModel().setFrame(1);
        java.awt.Image idle = view.getImage(worker, scene, 30, 30);
        local.getModel().setFrame(2);
        assertSame(idle, view.getImage(worker, scene, 30, 30));
        worker.setLocation(new net.thevpc.gaming.atom.model.ModelPoint(
                worker.getLocation().getX() + 0.4, worker.getLocation().getY()));
        local.getModel().setFrame(3);
        assertNotSame(idle, view.getImage(worker, scene, 30, 30));
        local.getModel().setFrame(4);
        assertSame(idle, view.getImage(worker, scene, 30, 30));
    }

    @Test
    public void localDashboardImagesCanBeRendered() throws Exception {
        java.awt.image.BufferedImage icon = new java.awt.image.BufferedImage(8, 8,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        net.thevpc.gaming.atom.presentation.ResizableImage image =
                new net.thevpc.gaming.atom.presentation.ResizableImage(icon);
        assertSame(icon, image.getImage(0, 0));
        assertSame(icon, image.getImage(0, 20));
        assertEquals(20, image.getImage(20, 20).getWidth(null));

        net.thevpc.gaming.atom.presentation.Game game = net.thevpc.gaming.atom.Atom.createGame();
        MainEngineLocal local = (MainEngineLocal) game.getGameEngine().getSceneEngine("mainLocal");
        java.lang.reflect.Method activate = net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineServer.class
                .getDeclaredMethod("sceneActivated");
        activate.setAccessible(true);
        activate.invoke(local);
        net.thevpc.gaming.atom.presentation.DefaultScene scene =
                (net.thevpc.gaming.atom.presentation.DefaultScene) game.getScene("mainLocal");
        java.lang.reflect.Method update = net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.MainScene.class
                .getDeclaredMethod("update");
        update.setAccessible(true);
        update.invoke(scene);
        net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker selectedWorker =
                local.findSprite(net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker.class);
        local.selectSprite(1, selectedWorker.getLocation(), selectedWorker.getId(), false);
        local.addSprite(new net.thevpc.gaming.atom.examples.soussecraft.main.model.etc.GotoLocationIndicator(
                1, new net.thevpc.gaming.atom.model.ModelPoint(23, 20)));
        scene.buildFrameLayers();
        scene.buildFrame();
        java.lang.reflect.Field frameField = net.thevpc.gaming.atom.presentation.DefaultScene.class.getDeclaredField("frameImage");
        frameField.setAccessible(true);
        assertNotNull(frameField.get(scene));


    }

    @Test
    public void localEngineBuildsWithoutStartingNetwork() {
        MainEngineLocal engine = new MainEngineLocal();
        assertNotNull(engine.getModel());
        assertEquals(80, engine.getModel().getSize().getWidth());
    }
    @Test
    public void framePerformanceProbe() throws Exception {
        net.thevpc.gaming.atom.presentation.Game game = net.thevpc.gaming.atom.Atom.createGame();
        net.thevpc.gaming.atom.presentation.DefaultScene scene = (net.thevpc.gaming.atom.presentation.DefaultScene) game.getScene("mainLocal");
        MainEngineLocal local = (MainEngineLocal) game.getGameEngine().getSceneEngine("mainLocal");
        java.lang.reflect.Method activate = net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineServer.class.getDeclaredMethod("sceneActivated");
        activate.setAccessible(true);
        activate.invoke(local);
        scene.buildFrameLayers();
        scene.buildFrame();
        java.lang.reflect.Field cacheField = net.thevpc.gaming.atom.presentation.DefaultScene.class.getDeclaredField("staticBoardFrame");
        cacheField.setAccessible(true);
        Object cachedTerrain = cacheField.get(scene);
        assertNotNull(cachedTerrain);
        scene.buildFrameLayers();
        scene.buildFrame();
        assertSame(cachedTerrain, cacheField.get(scene), "Static terrain should be reused between frames");
    }

    @Test
    public void nativeMouseDispatchTracksDragAndRightClick() throws Exception {
        net.thevpc.gaming.atom.presentation.Game game = net.thevpc.gaming.atom.Atom.createGame();
        MainEngineLocal local = (MainEngineLocal) game.getGameEngine().getSceneEngine("mainLocal");
        java.lang.reflect.Method activate = net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineServer.class.getDeclaredMethod("sceneActivated");
        activate.setAccessible(true);
        activate.invoke(local);
        net.thevpc.gaming.atom.presentation.DefaultScene scene =
                (net.thevpc.gaming.atom.presentation.DefaultScene) game.getScene("mainLocal");
        java.lang.reflect.Method update = net.thevpc.gaming.atom.examples.soussecraft.main.presentation.view.MainScene.class.getDeclaredMethod("update");
        update.setAccessible(true);
        update.invoke(scene);
        scene.buildFrameLayers();
        java.lang.reflect.Method flush = net.thevpc.gaming.atom.engine.DefaultSceneEngine.class.getDeclaredMethod("consumeFrameEvents");
        flush.setAccessible(true);
        java.awt.Component component = scene.toComponent();
        net.thevpc.gaming.atom.model.Sprite worker = local.findSprite(net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker.class);
        java.awt.Rectangle hit = scene.getSpriteView(worker).getShape(worker, scene).getBounds();
        int x = hit.x + hit.width / 2, y = hit.y + hit.height / 2;
        component.dispatchEvent(new java.awt.event.MouseEvent(component, java.awt.event.MouseEvent.MOUSE_PRESSED,
                1, java.awt.event.InputEvent.BUTTON1_DOWN_MASK, x, y, 1, false, java.awt.event.MouseEvent.BUTTON1));
        flush.invoke(local);
        component.dispatchEvent(new java.awt.event.MouseEvent(component, java.awt.event.MouseEvent.MOUSE_DRAGGED,
                2, java.awt.event.InputEvent.BUTTON1_DOWN_MASK, x + 70, y + 70, 0, false, java.awt.event.MouseEvent.BUTTON1));
        flush.invoke(local);
        java.lang.reflect.Field controllerField = net.thevpc.gaming.atom.presentation.DefaultScene.class.getDeclaredField("sceneControllers");
        controllerField.setAccessible(true);
        java.util.List<?> controllers = (java.util.List<?>) controllerField.get(scene);
        net.thevpc.gaming.atom.examples.soussecraft.main.presentation.controller.MainController controls =
                (net.thevpc.gaming.atom.examples.soussecraft.main.presentation.controller.MainController) controllers.get(0);
        assertNotNull(controls.getSelectionRectangle(), "Native drag must reach the controller");
        component.dispatchEvent(new java.awt.event.MouseEvent(component, java.awt.event.MouseEvent.MOUSE_RELEASED,
                3, 0, x + 70, y + 70, 1, false, java.awt.event.MouseEvent.BUTTON1));
        flush.invoke(local);
        assertNull(controls.getSelectionRectangle());
        net.thevpc.gaming.atom.model.ViewBox target = scene.getLayoutBox(
                new net.thevpc.gaming.atom.examples.soussecraft.main.model.etc.GotoLocationIndicator(
                        1, new net.thevpc.gaming.atom.model.ModelPoint(25, 20)));
        int tx = (int) target.getCenterX(), ty = (int) target.getCenterY();
        component.dispatchEvent(new java.awt.event.MouseEvent(component, java.awt.event.MouseEvent.MOUSE_PRESSED,
                4, java.awt.event.InputEvent.BUTTON3_DOWN_MASK, tx, ty, 1, false, java.awt.event.MouseEvent.BUTTON3));
        flush.invoke(local);
        component.dispatchEvent(new java.awt.event.MouseEvent(component, java.awt.event.MouseEvent.MOUSE_CLICKED,
                5, 0, tx, ty, 1, false, java.awt.event.MouseEvent.BUTTON3));
        flush.invoke(local);
        assertNotNull(local.findSprite(net.thevpc.gaming.atom.examples.soussecraft.main.model.etc.GotoLocationIndicator.class));
        component.dispatchEvent(new java.awt.event.MouseEvent(component, java.awt.event.MouseEvent.MOUSE_PRESSED,
                6, java.awt.event.InputEvent.BUTTON1_DOWN_MASK, x, y, 1, false, java.awt.event.MouseEvent.BUTTON1));
        component.dispatchEvent(new java.awt.event.MouseEvent(component, java.awt.event.MouseEvent.MOUSE_CLICKED,
                7, 0, x, y, 1, false, java.awt.event.MouseEvent.BUTTON1));
        flush.invoke(local);
        assertTrue(local.getPlayer(1).getSelection().contains(worker));
        component.dispatchEvent(new java.awt.event.MouseEvent(component, java.awt.event.MouseEvent.MOUSE_PRESSED,
                7, java.awt.event.InputEvent.BUTTON3_DOWN_MASK, tx, ty, 1, false, java.awt.event.MouseEvent.BUTTON3));
        component.dispatchEvent(new java.awt.event.MouseEvent(component, java.awt.event.MouseEvent.MOUSE_CLICKED,
                8, 0, tx, ty, 1, false, java.awt.event.MouseEvent.BUTTON3));
        flush.invoke(local);
        assertTrue(worker.getMainTask() instanceof net.thevpc.gaming.atom.engine.maintasks.FindPathToPointSpriteMainTask);
        net.thevpc.gaming.atom.model.ModelPoint movementTarget =
                ((net.thevpc.gaming.atom.engine.maintasks.FindPathToPointSpriteMainTask) worker.getMainTask()).getTarget();
        assertTrue(movementTarget.distance(new net.thevpc.gaming.atom.model.ModelPoint(25.5, 20.5)) < 2,
                "Worker must move to the right-clicked screen position");
        local.buildCommandCenter(1);
        assertTrue(local.isPlacingCommandCenter(1));
        net.thevpc.gaming.atom.model.ModelPoint site = clearBuildPointer(local, scene, worker);
        net.thevpc.gaming.atom.model.ViewBox buildScreen = scene.getLayoutBox(
                new net.thevpc.gaming.atom.examples.soussecraft.main.model.etc.GotoLocationIndicator(1, site));
        int bx = (int) buildScreen.getCenterX(), by = (int) buildScreen.getCenterY();
        component.dispatchEvent(new java.awt.event.MouseEvent(component, java.awt.event.MouseEvent.MOUSE_PRESSED,
                8, java.awt.event.InputEvent.BUTTON1_DOWN_MASK, bx, by, 1, false, java.awt.event.MouseEvent.BUTTON1));
        component.dispatchEvent(new java.awt.event.MouseEvent(component, java.awt.event.MouseEvent.MOUSE_CLICKED,
                9, 0, bx, by, 1, false, java.awt.event.MouseEvent.BUTTON1));
        flush.invoke(local);
        assertFalse(local.isPlacingCommandCenter(1));
        for (int frame = 0; frame < 105 && worker.getMainTask() != null; frame++) {
            worker.getMainTask().nextFrame(local, worker);
        }
        assertNotNull(local.findSprite(net.thevpc.gaming.atom.examples.soussecraft.main.model.structures.CommandCenter.class));
    }

    @Test
    public void terrainClickUsesSingleInverseProjectionAcrossMap() throws Exception {
        net.thevpc.gaming.atom.presentation.Game game = net.thevpc.gaming.atom.Atom.createGame();
        net.thevpc.gaming.atom.presentation.DefaultScene scene =
                (net.thevpc.gaming.atom.presentation.DefaultScene) game.getScene("mainLocal");
        scene.buildFrameLayers();
        java.lang.reflect.Field field = net.thevpc.gaming.atom.presentation.DefaultScene.class.getDeclaredField("interactiveLayers");
        field.setAccessible(true);
        net.thevpc.gaming.atom.presentation.layers.InteractiveLayer terrain = null;
        for (net.thevpc.gaming.atom.presentation.layers.InteractiveLayer layer :
                (net.thevpc.gaming.atom.presentation.layers.InteractiveLayer[]) field.get(scene)) {
            if (layer.getClass().getName().contains("FlatTextureInternalBoardLayer")) terrain = layer;
        }
        assertNotNull(terrain);
        for (int[] position : new int[][]{{22, 18}, {25, 20}, {30, 35}, {40, 40}}) {
            net.thevpc.gaming.atom.model.ModelPoint expected =
                    new net.thevpc.gaming.atom.model.ModelPoint(position[0], position[1]);
            net.thevpc.gaming.atom.model.Tile tile = scene.findTile(expected);
            net.thevpc.gaming.atom.model.ViewBox projected = scene.getLayoutBox(
                    new net.thevpc.gaming.atom.examples.soussecraft.main.model.etc.GotoLocationIndicator(1, expected));
            java.awt.event.MouseEvent click = new java.awt.event.MouseEvent(scene.toComponent(),
                    java.awt.event.MouseEvent.MOUSE_CLICKED, 1, 0,
                    (int) projected.getCenterX(), (int) projected.getCenterY(), 1, false,
                    java.awt.event.MouseEvent.BUTTON3);
            net.thevpc.gaming.atom.presentation.SceneMouseEvent event = terrain.mouseClicked(click);
            assertNotNull(event);
            assertEquals(tile, event.getObject());
            assertTrue(event.getPoint().distance(expected) < 2,
                    "Terrain click was mapped to a different tile at " + expected);
        }
    }

    @Test
    public void commandCenterPreviewAndPlacementShareBlockedCells() throws Exception {
        net.thevpc.gaming.atom.presentation.Game game = net.thevpc.gaming.atom.Atom.createGame();
        MainEngineLocal local = (MainEngineLocal) game.getGameEngine().getSceneEngine("mainLocal");
        java.lang.reflect.Method activate = net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineServer.class.getDeclaredMethod("sceneActivated");
        activate.setAccessible(true);
        activate.invoke(local);
        net.thevpc.gaming.atom.presentation.DefaultScene scene =
                (net.thevpc.gaming.atom.presentation.DefaultScene) game.getScene("mainLocal");
        net.thevpc.gaming.atom.model.Sprite worker = local.findSprite(
                net.thevpc.gaming.atom.examples.soussecraft.main.model.units.Worker.class);
        local.selectSprite(1, worker.getLocation(), worker.getId(), false);
        local.buildCommandCenter(1);
        net.thevpc.gaming.atom.model.ModelPoint occupied = worker.getLocation();
        MainEngineLocal.CommandCenterPlacement blocked = local.commandCenterPlacement(occupied);
        assertFalse(blocked.valid);
        assertTrue(blocked.blocked[2][4], "Worker tile must be shown red");
        assertFalse(local.placeCommandCenter(1, occupied));
        assertTrue(local.isPlacingCommandCenter(1), "Invalid click must keep placement mode active");
        net.thevpc.gaming.atom.model.ModelPoint clear = clearBuildPointer(local, scene, worker);
        assertTrue(local.commandCenterPlacement(clear).valid);
        assertTrue(local.placeCommandCenter(1, clear));
        assertFalse(local.isPlacingCommandCenter(1));
    }

}
