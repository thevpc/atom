package net.thevpc.gaming.atom.examples.palace.main.presentation.view.sprites;

import net.thevpc.gaming.atom.annotations.AtomSpriteView;
import net.thevpc.gaming.atom.presentation.DefaultSpriteView;
import net.thevpc.gaming.atom.presentation.SpriteDrawingContext;
import net.thevpc.gaming.atom.model.ViewBox;
import java.awt.*;

@AtomSpriteView(kind = "Jar")
public class JarView extends DefaultSpriteView {
    @Override public void draw(SpriteDrawingContext context) {
        ViewBox b = context.getSpriteBounds();
        Graphics2D g = context.getGraphics();
        int x=b.getX(), y=b.getY(), w=b.getWidth(), h=b.getHeight();
        g.setColor(new Color(89, 42, 28));
        g.fillOval(x+w/8, y+h/5, w*3/4, h*4/5);
        g.setColor(new Color(194, 104, 55));
        g.fillOval(x+w/5, y+h/4, w*3/5, h*2/3);
        g.setColor(new Color(78, 39, 28));
        g.fillRoundRect(x+w/5, y+h/9, w*3/5, Math.max(4,h/6), 5, 5);
        g.setColor(new Color(239, 177, 112));
        g.drawArc(x+w/3, y+h/3, w/3, h/2, 75, 150);
    }
}
