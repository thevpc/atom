/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package net.thevpc.gaming.atom.examples.palace.main.presentation.view.sprites;

import net.thevpc.gaming.atom.annotations.AtomSpriteView;
import net.thevpc.gaming.atom.model.Orientation;
import net.thevpc.gaming.atom.model.OrientationType;
import net.thevpc.gaming.atom.model.Sprite;
import net.thevpc.gaming.atom.examples.palace.main.model.Prince;
import net.thevpc.gaming.atom.presentation.ImageSpriteView;
import net.thevpc.gaming.atom.presentation.OrientationImageSelector;
import net.thevpc.gaming.atom.presentation.Scene;

/**
 *
 * @author Taha Ben Salah (taha.bensalah@gmail.com)
 */
@AtomSpriteView(kind = "Prince")
public class PrinceView extends ImageSpriteView {

    public PrinceView() {
//        super(1, 1, "person.png");
        super("/net/thevpc/gaming/atom/examples/palace/person.png", 13, 16, new OrientationImageSelector(OrientationType.PLUS_ORIENTATION) {
            @Override
            protected int getImageIndex(Sprite sprite, Scene view, long frame, Orientation dir, int player, double speed) {
                Prince prince = (Prince) sprite;
                boolean walking = prince.isGrounded() && Math.abs(sprite.getVelocity().getX()) > 1e-2;
                int anime_per_dir = 13;
                int anime_per_player = anime_per_dir * 4;
                int ndx_player = player <= 0 ? 0 : (player - 1) % 4;
                int ndx_dir = prince.isClimbing() ? 2 : prince.isFacingLeft() ? 1 : 0;
                int ndx_frame = prince.isClimbing()
                        ? (prince.getVerticalInput() == 0 ? 12 : (int) (frame / 2 % anime_per_dir))
                        : prince.isGrounded()
                        ? (walking ? (int) (frame % anime_per_dir) : 12)
                        : 11;
                int index = ndx_player * anime_per_player + ndx_dir * anime_per_dir + ndx_frame;
                return index;
            }
        });
    }
}
