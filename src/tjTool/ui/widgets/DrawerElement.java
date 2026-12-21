package tjTool.ui.widgets;

import arc.func.Cons;
import arc.scene.Element;

public class DrawerElement {
    public static Element by(Cons<Element> drawer) {
        return new Element() {
            @Override
            public void draw() {
                super.draw();
                drawer.get(this);
            }
        };
    }
}
