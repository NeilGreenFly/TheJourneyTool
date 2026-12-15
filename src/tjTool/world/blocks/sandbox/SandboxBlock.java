package tjTool.world.blocks.sandbox;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.gen.Teamc;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.world.meta.Env;
import tjTool.core.TjStat;
import tjTool.widgets.TjBar;
import tjTool.world.blocks.TjBlock;
import tjTool.world.graphics.TjDraw;

import static mindustry.Vars.tilesize;

public abstract class SandboxBlock extends TjBlock {
    public static Building input;
    public static int outputCount = 1000000;

    public boolean drawProximity = false;
    public boolean drawSelecting = true;

    public SandboxBlock(String name) {
        super(name);

        hasPower =
        outputsPower =
        consumesPower =
        conductivePower =
        hasItems =
        hasLiquids =
        unloadable = false;

        update = true;

        envEnabled = Env.any;
        schematicPriority = -9;
        canOverdrive = false;
        placeableLiquid = true;
        alwaysUnlocked = true;
    }

    @Override
    protected void beforeConfig() {
        super.beforeConfig();
        configurable = false;
        saveConfig = false;
        clearOnDoubleTap = false;
        deselectOnDoubleTap = true;
    }

    public TextureRegion atlasFind(String suffix) {
        return Core.atlas.find(Vars.content.transformName(name + "-" + suffix));
    }

    @Override
    public void setStats() {
        super.setStats();
        stats.add(TjStat.config, TjStat.acknowledgements(region));
    }

    @Override
    public void setBars() {
        addBar("health", TjBar.healthBar);
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid) {
        super.drawPlace(x, y, rotation, valid);
        if (!rotate) TjDraw.drawPlace(this, x, y, valid);
    }

    public abstract class BuildType extends TjBlock.BuildType {
        protected float selectingDrawRadius = 0;

        public boolean checkBuild(Building other) {
            return other != null && other.team == team;
        }

        public void drawSelecting() {
            if ((selectingDrawRadius = Mathf.lerpDelta(selectingDrawRadius, this == input ? 1f : -.1f, 0.1f)) > 0f) {
                var z = Draw.z();
                Draw.z(Layer.overlayUI);
                TjDraw.lightPoly(x, y, 4, block.size * tilesize * selectingDrawRadius, team.color);
                Draw.z(z);
            }
        }

        @Override
        public void draw() {
            super.draw();
            if (drawSelecting) drawSelecting();
        }

        @Override
        public void drawConfigure() {
            TjDraw.lightPoly(this, TjDraw.rainbow);
        }

        @Override
        public void drawSelect() {
            if (drawProximity && !rotate) proximity.each(
                    other -> checkBuild(other) && (other.block.hasItems || other.block.hasLiquids),
                    other -> Drawf.selected(other.tile, team.color));
        }

        public void dumpLiquid() {
            if (hasLiquids) liquids.each((it, ignore) -> dumpLiquid(it));
        }

        @Override
        public int acceptStack(Item item, int amount, Teamc source) {
            return 0;
        }

        @Override
        public void handleStack(Item item, int amount, Teamc source) {}

        @Override
        public boolean acceptItem(Building source, Item item) {
            return false;
        }

        @Override
        public void handleItem(Building source, Item item) {}

        @Override
        public boolean acceptLiquid(Building source, Liquid liquid) {
            return false;
        }

        @Override
        public void handleLiquid(Building source, Liquid liquid, float amount) {}
    }
}
