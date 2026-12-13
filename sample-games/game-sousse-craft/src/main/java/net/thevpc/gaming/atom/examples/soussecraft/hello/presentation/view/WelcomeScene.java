package net.thevpc.gaming.atom.examples.soussecraft.hello.presentation.view;

import java.awt.Color;
import java.awt.Font;
import net.thevpc.gaming.atom.annotations.AtomScene;
import net.thevpc.gaming.atom.model.Orientation;
import net.thevpc.gaming.atom.model.ViewBox;
import net.thevpc.gaming.atom.model.ViewPoint;
import net.thevpc.gaming.atom.presentation.Alignment;
import net.thevpc.gaming.atom.presentation.DefaultScene;
import net.thevpc.gaming.atom.presentation.components.SLabel;
import net.thevpc.gaming.atom.presentation.components.SList;
import net.thevpc.gaming.atom.presentation.components.SImage;
import net.thevpc.gaming.atom.presentation.components.SceneComponentState;
import net.thevpc.gaming.atom.presentation.components.TextStyle;
import net.thevpc.gaming.atom.presentation.layers.FillScreenGradientLayer;
import net.thevpc.gaming.atom.presentation.layers.Layer;
import net.thevpc.gaming.atom.examples.soussecraft.hello.model.AppRole;
import net.thevpc.gaming.atom.examples.soussecraft.hello.presentation.controller.WelcomeController;

@AtomScene(id = "welcome", sceneEngine = "welcome", tileWidth = 600, tileHeight = 400, title = "Sousse Craft")
public class WelcomeScene extends DefaultScene {
    private final SList modes = new SList("modes");

    public WelcomeScene() {
        super(600, 400);
        addLayer(new FillScreenGradientLayer(new Color(3, 81, 126), Color.DARK_GRAY, Orientation.NORTH));
        addController(new WelcomeController());
        Font font = new Font("verdana", Font.BOLD, 24);
        modes.add(AppRole.LOCAL_GAME, "Local / Offline");
        modes.add(AppRole.JOIN_GAME, "Join Game");
        modes.add(AppRole.HOST_GAME, "Host Game");
        modes.setBounds(new ViewBox(180, 155, 240, 32));
        modes.setSpacing(12);
        modes.setSelectedIndex(0);
        modes.setFocused(true);
        modes.setTextStyle(SceneComponentState.DEFAULT, new TextStyle("mode")
                .setFont(font).setForeColor(Color.WHITE).setAlignment(Alignment.CENTER));
        modes.setTextStyle(SceneComponentState.SELECTED, new TextStyle("selectedMode")
                .setFont(font).setForeColor(Color.YELLOW).setBackgroundColor(Color.BLUE.darker())
                .setFillBackground(true).setAlignment(Alignment.CENTER));
        modes.setTextStyle(SceneComponentState.FOCUSED.add(SceneComponentState.SELECTED),
                modes.getTextStyle(SceneComponentState.SELECTED));
        addComponent(modes, null, Layer.BACKGROUND_LAYER);

        SLabel hint = new SLabel("hint", "Up/Down: choose mode    Space: start");
        hint.setBounds(new ViewBox(30, 325, 540, 40));
        hint.setTextStyle(SceneComponentState.DEFAULT, new TextStyle("hint")
                .setFont(new Font("verdana", Font.PLAIN, 18))
                .setForeColor(Color.WHITE).setAlignment(Alignment.CENTER));
        addComponent(hint, null, Layer.BACKGROUND_LAYER);

        SImage image = new SImage("sousse-craft-logo", "images/sousse-craft-logo.png", getClass());
        image.setBounds(new ViewBox(0, 0, getCamera().getViewBounds().getWidth(), 145));
        image.setLocation(new ViewPoint(0, 0));
        image.setAlignment(Alignment.CENTER);
        addComponent(image, null, Layer.BACKGROUND_LAYER);
    }

    public AppRole getSelectedRole() {
        return (AppRole) modes.getSelectedValue();
    }

    public SList getModes() {
        return modes;
    }
}
