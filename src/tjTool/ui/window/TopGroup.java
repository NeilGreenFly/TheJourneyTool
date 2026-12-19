package tjTool.ui.window;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.scene.Element;
import arc.scene.event.Touchable;
import arc.scene.ui.layout.WidgetGroup;
import tjTool.ui.TjSettingTable;

import static mindustry.Vars.control;
import static tjTool.world.graphics.TjDraw.rainbow;

public class TopGroup extends WidgetGroup {
    public TopGroup() {
        name = "TJ";
        touchable = Touchable.childrenOnly;
        visibility = TjSettingTable.floatingBall::getBool;
        setFillParent(true);
        update(() -> {
            if (visible) toFront();
        });
        addChild(new Element() {
            @Override
            public void draw() {
                if (!TjSettingTable.cursorReferenceLines.getBool()) return;
                float w = Core.graphics.getWidth();
                float h = Core.graphics.getHeight();
                float x = control.input.getMouseX();
                float y = control.input.getMouseY();
                Draw.color(rainbow, 0.25f);
                Lines.stroke(10);
                Lines.square(x, y, 50);
                Lines.line(x + 50 + 5, y, w, y);
                Lines.line(x - 50 - 5, y, 0, y);
                Lines.line(x, y + 50 + 5, x, h);
                Lines.line(x, y - 50 - 5, x, 0);
                Draw.reset();
            }
        });
    }
}
