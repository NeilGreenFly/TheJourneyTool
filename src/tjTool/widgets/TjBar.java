package tjTool.widgets;

import arc.Core;
import arc.func.Func;
import arc.graphics.Color;
import arc.math.Interp;
import arc.math.Mathf;
import arc.scene.actions.Actions;
import arc.scene.ui.layout.Table;
import arc.util.Align;
import mindustry.gen.Building;
import mindustry.gen.Tex;
import mindustry.graphics.Pal;
import mindustry.ui.Bar;
import tjTool.world.graphics.TjDraw;

public final class TjBar {

    public static Func<Building, Bar> healthBar = build -> new Bar(
            () -> Core.bundle.get("stat.health", "rainbowHealth"),
            () -> TjDraw.rainbow,
            build::healthf).blink(Color.white);

    public static Func<Building, Bar> powerBar = build -> new Bar(
            () -> Core.bundle.get("bar.power"),
            () -> Pal.powerBar,
            () -> Mathf.zero(build.block.consPower.requestedPower(build)) && build.power.graph.getPowerProduced() + build.power.graph.getBatteryStored() > 0 ? 1 : build.power.status);

    public static Table loadingBar() {
        return loadingBar(Align.left);
    }

    public static Table loadingBar(int alignment) {
        return new Table(Tex.whiteui, it -> {
            it.update(() -> it.setOrigin(alignment));
            it.setTransform(true);
            it.actions(
                    Actions.alpha(0),
                    Actions.scaleTo(0, 1),
                    Actions.alpha(1),
                    Actions.scaleTo(1, 1, 1, Interp.linear),
                    Actions.alpha(0, 1, Interp.fastSlow)
            );
        });
    }

}
