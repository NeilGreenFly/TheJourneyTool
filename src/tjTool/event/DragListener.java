package tjTool.event;

import arc.Core;
import arc.Graphics;
import arc.input.KeyCode;
import arc.math.Mathf;
import arc.scene.Element;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.ui.layout.Table;
import arc.util.Tmp;

public class DragListener extends InputListener {
    protected final Table table;
    protected final Element frag;
    protected boolean dragging;
    protected float x;
    protected float y;

    public DragListener(Table table) {
        this(table, table);
    }

    public DragListener(Table table, Element frag) {
        this.table = table;
        this.frag = frag;
    }

    @Override
    public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button) {
        table.toFront();
        this.x = event.stageX;
        this.y = event.stageY;
        dragging = false;
        return true;
    }

    @Override
    public void touchDragged(InputEvent event, float x, float y, int pointer) {
        float dx = Mathf.clamp(table.x + event.stageX - this.x, 0, Core.graphics.getWidth() - table.getWidth()) - table.x;
        float dy = Mathf.clamp(table.y + event.stageY - this.y, 0, Core.graphics.getHeight() - table.getHeight()) - table.y;
        if (!dragging) {
            if (Tmp.v1.set(dx, dy).len() < 10) return;
            dragging = true;
            Core.scene.cancelTouchFocusExcept(this, frag);
        }
        this.x += dx;
        this.y += dy;
        table.moveBy(dx, dy);
    }

    @Override
    public void touchUp(InputEvent event, float x, float y, int pointer, KeyCode button) {
        dragging = false;
        checkPosition(table);
    }

    @Override
    public void enter(InputEvent event, float x, float y, int pointer, Element fromActor) {
        Core.graphics.cursor(Graphics.Cursor.SystemCursor.hand);
    }

    @Override
    public void exit(InputEvent event, float x, float y, int pointer, Element toActor) {
        if (pointer == -1) Core.graphics.restoreCursor();
    }

    public static void checkPosition(Table table) {
        table.setPosition(
                Mathf.clamp(table.x, 0, Core.graphics.getWidth() - table.getWidth()),
                Mathf.clamp(table.y, 0, Core.graphics.getHeight() - table.getHeight()));
    }
}
