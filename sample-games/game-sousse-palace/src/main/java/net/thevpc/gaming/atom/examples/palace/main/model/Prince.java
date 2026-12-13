package net.thevpc.gaming.atom.examples.palace.main.model;

import net.thevpc.gaming.atom.model.DefaultSprite;
import net.thevpc.gaming.atom.model.ModelVector;

/** Player state is kept in independent axes so steering cannot reset a jump. */
public class Prince extends DefaultSprite {
    public static final double JUMP_SPEED = 0.35;
    public static final double MOVE_SPEED = 0.16;

    private boolean grounded;
    private boolean facingLeft;
    private int horizontalInput;
    private int verticalInput;
    private boolean climbing;
    private boolean ladderEntryBlocked;
    private double velocityX;
    private double velocityY;

    public Prince() {
        setKind("Prince");
        setSize(1, 2);
        setVelocity(ModelVector.newCartesien(0, 0));
    }

    public boolean isGrounded() { return grounded; }
    public void setGrounded(boolean grounded) { this.grounded = grounded; }
    public boolean isFacingLeft() { return facingLeft; }
    public void setFacingLeft(boolean facingLeft) { this.facingLeft = facingLeft; }
    public int getVerticalInput() { return verticalInput; }
    public void setVerticalInput(int verticalInput) { this.verticalInput = verticalInput; }
    public boolean isClimbing() { return climbing; }
    public boolean isLadderEntryBlocked() { return ladderEntryBlocked; }
    public void setLadderEntryBlocked(boolean blocked) { this.ladderEntryBlocked = blocked; }
    public void setClimbing(boolean climbing) { this.climbing = climbing; }
    public int getHorizontalInput() { return horizontalInput; }
    public void setHorizontalInput(int horizontalInput) { this.horizontalInput = horizontalInput; }

    @Override
    public ModelVector getVelocity() {
        return ModelVector.newCartesien(velocityX, velocityY);
    }

    @Override
    public Prince setVelocity(ModelVector velocity) {
        velocityX = velocity.getX();
        velocityY = velocity.getY();
        super.setVelocity(velocity);
        return this;
    }
}
