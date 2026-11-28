package tjTool.world.blocks.sandbox;

import arc.scene.ui.layout.Table;
import mindustry.gen.Building;
import mindustry.gen.Icon;
import mindustry.gen.Tex;
import mindustry.graphics.Drawf;
import mindustry.world.blocks.defense.BaseShield;
import tjTool.widgets.TjBar;
import tjTool.world.graphics.TjDraw;
import tjTool.core.TjStat;

import static mindustry.Vars.tilesize;
import static tjTool.world.LazyGetter.validColor;
import static tjTool.widgets.TjTable.iconSize;

public class ShieldSource extends BaseShield {
    public ShieldSource(String name) {
        super(name);
        size = 3;
        hasPower = false;
        rebuildable = true;
        configurable = true;
        saveConfig = true;
        alwaysUnlocked = true;
        placeableLiquid = true;
        config(Float.class, (BuildingType build, Float v) -> build.optionalEfficiency = v);
        lastConfig = 1f;
    }

    @Override
    public void setStats() {
        super.setStats();
        stats.add(TjStat.config, TjStat.acknowledgements(region));
    }

    @Override
    public void setBars() {
        super.setBars();
        addBar("health", TjBar.healthBar);
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid) {
        super.drawPlace(x, y, rotation, valid);
        Drawf.dashCircle(x * tilesize + offset, y * tilesize + offset, (lastConfig != null ? (float) lastConfig : 0) * radius, TjDraw.rainbow);
    }

    @SuppressWarnings("unused")
    public class BuildingType extends BaseShieldBuild {
        @Override
        public void buildConfiguration(Table table) {
            table.reset();
            table.background(Tex.pane).left();
            table.image(region).tooltip(localizedName, true).size(iconSize).pad(10);
            table.slider(0, 1, 0.05f, optionalEfficiency, this::configure).width(200).row();
            table.image(Icon.resize).tooltip("@stat.range", true).size(iconSize).pad(10);
            table.label(() -> String.format("%.2f / %.2f", optionalEfficiency * radius / tilesize, radius / tilesize)).color(validColor(enabled)).expandX().right();
        }

        @Override
        public boolean onConfigureBuildTapped(Building other) {
            if (this == other) deselect();
            return this != other;
        }

        @Override
        public void updateConsumption() {
            efficiency = enabled ? optionalEfficiency : 0;
        }

        @Override
        public void drawSelect() {
            super.drawSelect();
            Drawf.dashCircle(x, y, optionalEfficiency * radius, TjDraw.rainbow);
        }

        @Override
        public void drawConfigure() {
            drawSelect();
            TjDraw.lightPoly(this, TjDraw.rainbow);
        }

        @Override
        public Object config() {
            return optionalEfficiency;
        }
    }
}
