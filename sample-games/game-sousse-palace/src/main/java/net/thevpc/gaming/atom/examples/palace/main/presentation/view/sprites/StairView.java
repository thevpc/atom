package net.thevpc.gaming.atom.examples.palace.main.presentation.view.sprites;

import net.thevpc.gaming.atom.annotations.AtomSpriteView;
import net.thevpc.gaming.atom.presentation.DefaultSpriteView;
import net.thevpc.gaming.atom.presentation.SpriteDrawingContext;
import net.thevpc.gaming.atom.model.ViewBox;
import java.awt.*;

@AtomSpriteView(kind = "Stair")
public class StairView extends DefaultSpriteView {
    @Override public void draw(SpriteDrawingContext context) {
        ViewBox b = context.getSpriteBounds();
        Graphics2D g = context.getGraphics();
        int x=b.getX(), y=b.getY(), w=b.getWidth(), h=b.getHeight();
        g.setColor(new Color(91, 76, 67));
        g.fillPolygon(new int[]{x,x+w,x+w}, new int[]{y+h,y,y+h}, 3);
        g.setColor(new Color(210, 176, 122));
        g.setStroke(new BasicStroke(4));
        g.drawLine(x,y+h,x+w,y);
        g.setStroke(new BasicStroke(1));
        for (int i=1;i<6;i++) {
            int sx=x+w*i/6, sy=y+h-h*i/6;
            g.drawLine(sx,sy,sx+Math.max(4,w/12),sy);
        }
    }
}
