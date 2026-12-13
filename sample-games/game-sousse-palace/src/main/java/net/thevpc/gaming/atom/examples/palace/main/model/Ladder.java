package net.thevpc.gaming.atom.examples.palace.main.model;

import net.thevpc.gaming.atom.model.DefaultSprite;

public class Ladder extends DefaultSprite {
    public Ladder() {
        setKind("Ladder");
        setSize(1, 7);
        setCrossable(true);
    }
}
