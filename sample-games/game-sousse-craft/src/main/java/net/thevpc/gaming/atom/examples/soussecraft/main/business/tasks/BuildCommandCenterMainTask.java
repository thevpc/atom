package net.thevpc.gaming.atom.examples.soussecraft.main.business.tasks;

import net.thevpc.gaming.atom.model.Sprite;
import net.thevpc.gaming.atom.examples.soussecraft.main.model.structures.CommandCenter;

public class BuildCommandCenterMainTask extends BuildMainTask {
    @Override
    public Sprite createBuilding() {
        return new CommandCenter();
    }

    @Override
    public String toString() {
        return "Build Command Center";
    }
}
