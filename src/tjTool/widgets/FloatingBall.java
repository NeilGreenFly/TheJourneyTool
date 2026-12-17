package tjTool.widgets;

import arc.Core;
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
import static tjTool.core.TjVars.iconSize;
import static tjTool.core.TjVars.uiSize;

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
        root.add(new ImageButton(new TextureRegion(theJourney.iconTexture), Styles.clearNoneTogglei)).with(it -> {
            it.resizeImage(iconSize);
            it.clicked(() -> collapser.setCollapsed(!it.isChecked(), false));
        }).size(44).row();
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
}
