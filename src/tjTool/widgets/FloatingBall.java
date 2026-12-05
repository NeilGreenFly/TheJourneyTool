package tjTool.widgets;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.TextureRegion;
import arc.scene.event.Touchable;
import arc.scene.ui.ImageButton;
import arc.scene.ui.layout.Collapser;
import arc.scene.ui.layout.Table;
import arc.util.Align;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.gen.Icon;
import mindustry.gen.Tex;
import mindustry.ui.Styles;
import tjTool.dialogs.SettingsViewerDialog;
import tjTool.dialogs.TjDialog;
import tjTool.event.DragListener;

import static tjTool.TheJourney.theJourney;
import static tjTool.event.DragListener.checkPosition;
import static tjTool.widgets.TjTable.iconSize;
import static tjTool.widgets.TjTable.uiSize;
import static tjTool.world.LazyGetter.apply;

public final class FloatingBall {
    public static TopGroup topGroup = new TopGroup();
    public static Table root;
    public static boolean runaway;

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
            it.button(Icon.logic, Styles.clearNonei, TjDialog.blockListDialog::show).row();
            it.button(Icon.settings, Styles.clearNonei, SettingsViewerDialog::show).row();
        }, true);
        root.add(apply(new ImageButton(new TextureRegion(theJourney.iconTexture), Styles.clearNoneTogglei), it -> {
            it.resizeImage(iconSize);
            it.clicked(() -> collapser.setCollapsed(!it.isChecked(), false));
        })).size(44).row();
        root.add(collapser).row();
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

    @SuppressWarnings("unused")
    public static class Window extends Table {
        public Window() {
            super(Tex.paneLeft);
            addListener(new DragListener(this));
            touchable = Touchable.enabled;
            margin(0, 10, 0, 0).top().left();
            setOrigin(Align.topLeft);

            var collapser = new Collapser(it -> it.add().height(100), false);
            table(Tex.whiteui, top -> {
                top.add("> Meow").expand().left().pad(10);
                top.add(new ImageButton(Icon.none, Styles.clearNoneTogglei)).size(iconSize).with(it -> {
                    var style = it.getStyle();
                    style.checked = Styles.none;
                    it.changed(() -> {
                        style.imageUp = it.isChecked() ? Icon.downOpen : Icon.upOpen;
                        collapser.setCollapsed(!it.isChecked(), false);
                        pack();
                    });
                }).get().fireClick();
                top.button(Icon.cancel, Styles.clearNonei, () -> {}).size(iconSize);
            }).color(Color.darkGray).height(iconSize).growX().row();
            add(collapser).growX().row();
        }
    }
}
