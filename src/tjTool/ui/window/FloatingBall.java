package tjTool.ui.window;

import arc.Core;
import arc.func.Boolp;
import arc.graphics.g2d.TextureRegion;
import arc.scene.event.Touchable;
import arc.scene.style.Drawable;
import arc.scene.ui.Dialog;
import arc.scene.ui.ImageButton;
import arc.scene.ui.layout.Collapser;
import arc.scene.ui.layout.Table;
import arc.util.Align;
import arc.util.Nullable;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.gen.Icon;
import mindustry.gen.Tex;
import mindustry.ui.Styles;
import tjTool.event.DragListener;
import tjTool.ui.dialogs.TjDialog;
import tjTool.ui.widgets.FLabelDebugTable;

import static tjTool.TheJourney.theJourney;
import static tjTool.TjVars.iconSize;
import static tjTool.TjVars.uiSize;
import static tjTool.event.DragListener.checkPosition;
import static tjTool.world.LazyGetter.apply;

public final class FloatingBall {
    public static TopGroup topGroup = new TopGroup();
    public static Table root;
    public static boolean runaway;

    private static @Nullable Window window;

    public static void load() {
        root = new Table(Tex.paneLeft, it -> {
            it.touchable = Touchable.enabled;
            it.addListener(new DragListener(it));
            if (runaway) runaway(it);
        });
        Core.scene.add(topGroup);
        topGroup.addChild(root);
        root.setPosition(0, Core.graphics.getHeight() / 2f, Align.left);
        root.setTransform(true);
        root.update(() -> {
            float x = root.getX(Align.left);
            float y = root.getY(Align.top);
            root.pack();
            root.setPosition(x, y, Align.topLeft);
            checkPosition(root);
        });
        inner();
    }

    private static void inner() {
        var collapser = new Collapser(it -> {
            it.defaults().size(uiSize);
            addButton(it, Icon.logic, TjDialog.blockListDialog);
            addButton(it, Icon.settings, TjDialog.settingsViewerDialog);
            addButton(it, Icon.crafting, () -> { if (!Window.destroyWhenIsNotGame.get()) setPosition(new BarWindow()); }, () -> false);
            addButton(it, Icon.edit, () -> {
                if (window == null) window = apply(Window.window("FLabel Debug", table ->
                        table.add(new FLabelDebugTable()).minWidth(400).growX()),
                        (FloatingBall::setPosition)).destroyed(() -> window = null);
                else window.destroy();
            }, () -> window != null);
            addButton(it, Icon.pick, () -> setPosition(new PickWindow()), () -> false);
        }, true);
        root.add(new ImageButton(new TextureRegion(theJourney.iconTexture), Styles.clearNoneTogglei)).with(it -> {
            it.resizeImage(iconSize);
            it.clicked(() -> collapser.setCollapsed(!it.isChecked(), false));
        }).size(44).row();
        root.add(collapser).row();
    }

    private static void addButton(Table table, Drawable icon, Dialog dialog) {
        addButton(table, icon, dialog::toggle, dialog::isShown);
    }

    private static void addButton(Table table, Drawable icon, Runnable listener, Boolp isChecked) {
        table.button(icon, Styles.clearNoneTogglei, listener).with(b -> b.update(() -> b.setChecked(isChecked.get()))).row();
    }

    private static void setPosition(Window window) {
        window.setPosition(root.getX(Align.right), root.getY(Align.top), Align.topLeft);
    }

    private static void runaway(Table table) {
        table.update(() -> { // 会逃跑的按钮
            var v = Tmp.v1.set(table.getX(Align.center), table.getY(Align.center))
                    .sub(Vars.control.input.getMouseX(), Vars.control.input.getMouseY());
            float speed = 10000 / v.len2();
            v.nor();
            table.moveBy(v.x * speed, v.y * speed);
            checkPosition(table);
        });
    }
}
