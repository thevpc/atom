package net.thevpc.gaming.atom.examples.palace.main.presentation.view.sprites;

import net.thevpc.gaming.atom.annotations.AtomSpriteView;
import net.thevpc.gaming.atom.presentation.DefaultSpriteView;
import net.thevpc.gaming.atom.presentation.SpriteDrawingContext;
import net.thevpc.gaming.atom.model.ViewBox;
import java.awt.*;

@AtomSpriteView(kind = "Ladder")
public class LadderView extends DefaultSpriteView {
    @Override public void draw(SpriteDrawingContext context) {
        ViewBox b = context.getSpriteBounds();
        Graphics2D g = context.getGraphics();
        int x=b.getX(), y=b.getY(), w=b.getWidth(), h=b.getHeight();
        int left=x+w/4, right=x+w*3/4;
        g.setColor(new Color(100, 62, 31));
        g.setStroke(new BasicStroke(5));
        g.drawLine(left,y,left,y+h);
        g.drawLine(right,y,right,y+h);
        g.setColor(new Color(222, 169, 93));
        g.setStroke(new BasicStroke(4));
        for (int rung=y+12;rung<y+h;rung+=20) g.drawLine(left,rung,right,rung);
    }
}
