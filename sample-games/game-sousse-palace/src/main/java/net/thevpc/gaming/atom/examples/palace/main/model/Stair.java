package net.thevpc.gaming.atom.examples.palace.main.model;

import net.thevpc.gaming.atom.model.DefaultSprite;

/** Walkable slope from the lower platform at its left to the upper at its right. */
public class Stair extends DefaultSprite {
    public Stair() {
        setKind("Stair");
        setSize(3, 1);
        setCrossable(true);
    }

    public double surfaceY(double centerX) {
        return getLocation().getY() + getHeight()
                - (centerX - getLocation().getX()) / getWidth() * getHeight();
    }
}
