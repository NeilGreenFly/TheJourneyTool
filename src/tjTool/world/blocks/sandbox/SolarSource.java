package tjTool.world.blocks.sandbox;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import mindustry.gen.Building;
import mindustry.world.blocks.power.SolarGenerator;
import tjTool.core.TjStat;
import tjTool.widgets.TjBar;
import tjTool.world.AutoTile;
import tjTool.world.graphics.TjDraw;

import static arc.math.geom.Geometry.d8;
import static mindustry.world.blocks.power.PowerNode.makeBatteryBalance;
import static mindustry.world.blocks.power.PowerNode.makePowerBalance;
import static tjTool.world.AutoTile.*;
import static tjTool.world.LazyGetter.*;
import static tjTool.world.blocks.sandbox.SandboxBlock.outputCount;

public class SolarSource extends SolarGenerator {
    TextureRegion[] regions;

    public SolarSource(String name) {
        super(name);
        size = 1;
        health = 40;
        canOverdrive = false;
        placeableLiquid = true;
        alwaysUnlocked = true;
        allowRectanglePlacement = true;
        powerProduction = outputCount / 60f;
    }

    @Override
    public void load() {
        super.load();
        regions = atlasRegions(Core.atlas.find(name + "-atlas"), 32, 32, 0);
    }

    @Override
    public void setStats() {
        super.setStats();
        stats.add(TjStat.config, TjStat.acknowledgements(region));
    }

    @Override
    public void setBars() {
        addBar("health", TjBar.healthBar);
        addBar("power", makePowerBalance());
        addBar("batteries", makeBatteryBalance());
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid) {
        super.drawPlace(x, y, rotation, valid);
        TjDraw.drawPlace(this, x, y, valid);
    }

    @SuppressWarnings("unused")
    public class BuildingType extends SolarGeneratorBuild implements AutoTile {
        protected int bits;

        @Override
        public boolean checkBuild(Building other) {
            return other instanceof BuildingType && other.block == block && other.team == team;
        }

        @Override
        public void draw() {
            Draw.rect(regions[tileMap[bits]], x, y);
        }

        @Override
        public void updateTile() {
            productionEfficiency = Mathf.num(enabled);
        }

        @Override
        public void updateProximity() {
            super.updateProximity();
            proximityTileUpdate();
            for (var point : d8)
                asLet(tile.nearby(point).build, BuildingType.class, BuildingType::proximityTileUpdate);
        }

        public void proximityTileUpdate() {
            bits = getIndex8(this);
        }
    }
}
