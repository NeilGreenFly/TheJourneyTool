package tjTool.world.blocks;

import arc.func.Cons2;
import arc.graphics.g2d.TextureRegion;
import arc.scene.ui.layout.Table;
import arc.util.Eachable;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Building;
import mindustry.ui.fragments.BlockConfigFragment;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.draw.DrawBlock;
import mindustry.world.draw.DrawDefault;
import mindustry.world.meta.BlockGroup;
import tjTool.world.Bundle;

import static mindustry.Vars.tilesize;

public abstract class TjBlock extends Block implements Bundle {
    public DrawBlock drawer;

    /** If true, double-tapping this configurable block to deselect it. */
    public boolean deselectOnDoubleTap;

    @Override
    public String namespace() {
        return getContentType().name();
    }

    @Override
    public String specificKey() {
        return name;
    }

    public TjBlock(String name) {
        super(name);
        config();
        solid = true;
        destructible = true;
        rotateDraw = false;
        noUpdateDisabled = true;
        selectionRows = 5;
        selectionColumns = 6;
        regionRotated1 = -2;
        regionRotated2 = -2;
    }

    /**
     * @see mindustry.io.TypeIO
     */
    protected void config() {}

    protected <T extends BuildType> void config(int count, Cons2<T, String[]> config) {
        config(String.class, (T building, String args) -> {
            var arr = args.split(";");
            if (arr.length == count) config.get(building, arr);
        });
    }

    protected DrawBlock defaultDrawer() {
        return new DrawDefault();
    }

    @Override
    public void load() {
        super.load();
        if (drawer == null) drawer = defaultDrawer();
        drawer.load(this);
    }

    @Override
    public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list) {
        drawer.drawPlan(this, plan, list);
    }

    @Override
    protected TextureRegion[] icons() {
        return drawer.finalIcons(this);
    }

    @Override
    public boolean canReplace(Block other) {
        return other.alwaysReplace || !other.privileged && other.replaceable
                && ((other == this && (rotate && quickRotate)) || (other != this && (group != BlockGroup.none && canReplaceByGroup(other))))
                && (other.size == size || (other.size < size && (group.anyReplace || (subclass != null && other.subclass == subclass)))
        );
    }

    public boolean canReplaceByGroup(Block other) {
        return other.group == group;
    }

    public void drawPlaceText(String text, Tile tile, boolean valid) { // @return float
        drawPlaceText(text, tile.x, tile.y, valid);
    }

    public float pos(int n) {
        return n * tilesize + offset;
    }

    public abstract class BuildType extends Building {
        private static Table currTable;

        @Override
        public void draw() {
            drawer.draw(this);
        }

        @Override
        public void drawLight() {
            super.drawLight();
            drawer.drawLight(this);
        }

        protected final void rebuildConfigFrag() {
            if (currTable == null) return;
            currTable.background(null).clear();
            currTable.reset();
            buildConfiguration(currTable);
            currTable.pack();
        }

        /** @see BuildType#buildConfiguration(Table) */
        public void buildConfigFrag(Table table) {}

        /** @see BlockConfigFragment#showConfig(Building) */
        @Override
        public final void buildConfiguration(Table table) {
            (currTable = table).reset();
            buildConfigFrag(table);
        }

        @Override
        public boolean onConfigureBuildTapped(Building other) {
            if (!deselectOnDoubleTap) return super.onConfigureBuildTapped(other);
            if (this == other) deselect();
            return this != other;
        }
    }
}
