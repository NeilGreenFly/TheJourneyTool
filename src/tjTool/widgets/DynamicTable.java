package tjTool.widgets;

import arc.scene.ui.layout.Table;
import arc.util.Align;
import arc.util.Nullable;
import mindustry.gen.Building;
import mindustry.ui.fragments.BlockConfigFragment;
import tjTool.content.TjEvents;

import static mindustry.Vars.*;
import static tjTool.world.LazyGetter.*;

/**
 * 动态设置配置面板锚点建筑
 * @author NeilGreenFly
 */
public final class DynamicTable {
    private static @Nullable Building building;
    private static @Nullable Table table;

    static {
        TjEvents.update(DynamicTable::run);
    }

    /**
     * 将面板绑定至新的锚点建筑
     * @param table 原始 table
     * @param building 待绑定的锚点建筑
     */
    public static void set(Table table, Building building) {
        DynamicTable.building = building;
        DynamicTable.table = table;
    }

    private static void run() {
        let(table, it -> {
            it.update(run(it));
            table = null;
        });
    }

    private static Runnable run(Table table) {
        var selected = frag().getSelected();
        return () -> {
            if (shouldHide(selected) || selected.shouldHideConfigure(player) || shouldHide(building)) {
                hide(table);
            } else {
                table.setOrigin(Align.center);
                building.updateTableAlign(table);
            }
        };
    }

    private static boolean shouldHide(Building building) {
        return building == null || building.block.isAir() || !building.isValid();
    }

    private static void hide(Table it) {
        frag().hideConfig();
        it.update(null);
        building = null;
        table = null;
    }

    private static BlockConfigFragment frag() {
        return control.input.config;
    }
}
