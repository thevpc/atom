package net.thevpc.gaming.atom.examples.soussecraft.hello.presentation.controller;

import net.thevpc.gaming.atom.engine.GameEngine;
import net.thevpc.gaming.atom.presentation.SceneController;
import net.thevpc.gaming.atom.presentation.SceneKeyEvent;
import net.thevpc.gaming.atom.examples.soussecraft.hello.model.AppRole;
import net.thevpc.gaming.atom.examples.soussecraft.hello.presentation.view.WelcomeScene;
import net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineClient;
import net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineLocal;
import net.thevpc.gaming.atom.examples.soussecraft.main.business.MainEngineServer;

public class WelcomeController implements SceneController {
    @Override
    public void keyPressed(SceneKeyEvent e) {
        if (e.getKeyCode() != net.thevpc.gaming.atom.presentation.KeyCode.SPACE
                && e.getKeyCode() != net.thevpc.gaming.atom.presentation.KeyCode.ENTER) {
            return;
        }
        WelcomeScene scene = (WelcomeScene) e.getScene();
        AppRole role = scene.getSelectedRole();
        GameEngine gameEngine = e.getGameEngine();
        gameEngine.getProperties().setProperty(AppRole.class.getName(), role);
        switch (role) {
            case LOCAL_GAME:
                gameEngine.setActiveSceneEngine(MainEngineLocal.class);
                break;
            case JOIN_GAME:
                gameEngine.setActiveSceneEngine(MainEngineClient.class);
                break;
            case HOST_GAME:
                gameEngine.setActiveSceneEngine(MainEngineServer.class);
                break;
        }
        e.setConsumed(true);
    }
}
