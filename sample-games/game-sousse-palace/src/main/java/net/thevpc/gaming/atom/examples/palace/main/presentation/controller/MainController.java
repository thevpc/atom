/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package net.thevpc.gaming.atom.examples.palace.main.presentation.controller;

import net.thevpc.gaming.atom.presentation.KeyCode;
import net.thevpc.gaming.atom.presentation.SceneController;
import net.thevpc.gaming.atom.presentation.SceneKeyEvent;
import net.thevpc.gaming.atom.examples.palace.main.engine.MainEngine;

/**
 *
 * @author Taha Ben Salah (taha.bensalah@gmail.com)
 */
public class MainController implements SceneController {

    private boolean jumpWasDown;

    public MainController() {
    }

    @Override
    public void keyPressed(SceneKeyEvent e) {
        process(e);
    }

    public void keyReleased(SceneKeyEvent e) {
        process(e);
    }

    public void process(SceneKeyEvent e) {
        MainEngine scene = e.getScene().getSceneEngine();
        boolean left = false;
        boolean right = false;
        boolean jump = false;
        boolean up = false;
        boolean down = false;
        for (KeyCode kc : e.getKeyCodes()) {
            switch (kc) {
                case LEFT: {
                    left = true;
                    break;
                }
                case RIGHT: {
                    right = true;
                    break;
                }
                case UP: { up = true; break; }
                case DOWN: { down = true; break; }
                case SPACE: {
                    jump = true;
                    break;
                }
            }
        }
        scene.climb(up ? -1 : down ? 1 : 0);
        boolean jumpPressed = jump && !jumpWasDown;
        jumpWasDown = jump;
        if ((up || down) && !jumpPressed) {
            scene.hold();
        } else if (left && jumpPressed) {
            scene.jumpLeft();
        }else if (right && jumpPressed) {
            scene.jumpRight();
        } else if (left) {
            scene.moveLeft();
        } else if (right) {
            scene.moveRight();
        } else if(jumpPressed){
            scene.jumpUp();
        }else{
            scene.hold();
        }
    }

}
