package tjTool.ui.window;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.input.KeyCode;
import arc.math.Mathf;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.ui.Image;
import arc.scene.ui.ImageButton;
import arc.util.Align;
import arc.util.Nullable;
import arc.util.Time;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.gen.Icon;
import mindustry.ui.Styles;
import tjTool.world.graphics.TjDraw;

import static tjTool.TjVars.*;
import static tjTool.world.LazyGetter.apply;

public class BarWindow extends Window {
    protected @Nullable Building building;
    protected boolean isDragging;
    protected boolean isHovering;

    public BarWindow() {
        super(top -> {
            top.image(Icon.crafting).color(Color.gray).pad(10);
            top.add("bar").color(Color.gray);
        }, null);
        update(() -> {
            if (destroyWhenIsNotGame.get() || (building != null && building.dead()))
                destroy();
        });
        visible(() -> !Vars.ui.paused.isShown());
        hovered(() -> isHovering = true);
        exited(() -> isHovering = false);
    }

    @Override
    protected void build() {
        content.stack(
                apply(new Image(Styles.flatDown), it -> it.update(() -> it.color.a(Mathf.absin(Time.globalTime, 5, 1)))),
                apply(new ImageButton(Icon.add, Styles.clearNonei), it -> it.addListener(new InputListener() {
                    @Override
                    public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button) {
                        return isDragging = true;
                    }

                    @Override
                    public void touchUp(InputEvent event, float x, float y, int pointer, KeyCode button) {
                        isDragging = false;
                        rebuild(inputBuild());
                    }
                }))
        ).size(uiSize * 2).pad(10).row();
        content.table(table -> {
            table.image(Icon.up).pad(10);
            table.labelWrap("拖拽按钮至建筑上以追踪");
        });
    }

    public void rebuild(Building building) {
        if (building == null) return;
        this.building = building;
        topTable.clearChildren();
        topTable.image(building.block.uiIcon).size(iconSize).pad(10);
        topTable.add(building.block.localizedName + ": (" + building.tile.x + ", " + building.tile.y + ")").color(Color.gray).visible(() -> !isNotCollapsed.get());
        content.clearChildren();
        content.table(table -> {
            table.image(building.block.uiIcon).size(iconSize);
            table.add(building.block.localizedName + ": (" + building.tile.x + ", " + building.tile.y + ")").color(Color.gray).pad(10);
            table.button(Icon.refresh, Styles.clearNonei, () -> rebuild(this.building)).size(uiSize).expandX().right();
        }).growX().row();
        content.table(bars -> {
            bars.defaults().growX().minWidth(300).height(18).pad(4);
            building.displayBars(bars);
        }).growX();
        resize();
    }

    public void guide(Building building) {
        var pos = building != null ? Core.input.mouseScreen(building.x, building.y) : Core.input.mouse();
        Draw.color(TjDraw.rainbow);
        Lines.stroke(5);
        Lines.line(getX(Align.center), getY(Align.center), pos.x, pos.y);
        if (building != null) Lines.square(pos.x, pos.y, building.block.size * halfSize * Vars.renderer.getDisplayScale());
        Draw.reset();
    }

    @Override
    public void draw() {
        super.draw();
        if (isHovering && building != null) guide(building);
        else if (isDragging) guide(inputBuild());
    }
}
