package tjTool.world.blocks.anvil;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.TextureRegion;
import arc.math.geom.Point2;
import arc.scene.ui.layout.Table;
import arc.util.Nullable;
import mindustry.entities.Effect;
import mindustry.game.Team;
import mindustry.graphics.BlockRenderer;
import mindustry.world.Tile;
import tjTool.world.blocks.TjBlock;
import tjTool.world.graphics.TjColor;

import static arc.math.Angles.randLenVectors;
import static mindustry.Vars.state;
import static tjTool.world.graphics.TjDraw.beacon;
import static tjTool.widgets.TjDrawable.frame;

public abstract class AnvilAddon extends TjBlock {
    public static Effect anvilEffect = new Effect(240, e -> randLenVectors(e.id, 2, e.finpow() * 20, (x, y) -> {
        var build = (Anvil.BuildType) e.data;
        var f = e.finpowdown();
        var a = e.foutpowdown();
        var cx = e.x + x + (build.x - e.x - x) * f;
        var cy = e.y + y + (build.y - e.y - y) * f;
        var r = 2 * e.fin();
        Draw.color(e.color, a * 2);
        Fill.poly(cx, cy, 4, r);
        beacon(2);
        beacon(cx, cy, r, e.color, 0.3f * f);
    }));

    public Color color = TjColor.anvil;

    public AnvilAddon(String name) {
        super(name);
        customShadow = true;
        rotate = true;
        quickRotate = false;
        update = true;
        configurable = true;
        deselectOnDoubleTap = true;
    }

    @Override
    protected TextureRegion[] icons() {
        return new TextureRegion[]{region};
    }

    public @Nullable Tile tileNearby(Tile tile, Point2[] geometry, int rotation) {
        return tile.nearby((size / 2 + 1) * geometry[rotation].x, (size / 2 + 1) * geometry[rotation].y);
    }

    public Anvil.BuildType checkCore(Tile tile, Team team, int rotation) {
        return tile.build instanceof Anvil.BuildType build && build.team == team ? build : null;
    }

    @Override
    public boolean canPlaceOn(Tile tile, Team team, int rotation) {
        return checkCore(tile, team, rotation) != null || state.isEditor();
    }

    @Override
    public void drawShadow(Tile tile) {
        if (tile.build == null) return;
        Draw.color(0f, 0f, 0f, BlockRenderer.shadowColor.a);
        Draw.rect(customShadowRegion, tile.build.x, tile.build.y, tile.build.rotation * 90);
        Draw.color();
    }

    public abstract class BuildType extends TjBlock.BuildType {
        public @Nullable Anvil.BuildType anvil;

        public void anvilUpdateTile() {}

        @Override
        public void updateTile() {
            if (anvil != null) anvilUpdateTile();
        }

        @Override
        public void onProximityUpdate() {
            anvil = checkCore(tile, team, rotation);
        }

        @Override
        public void buildConfiguration(Table table) {
            super.buildConfiguration(table);
            table.background(frame).table(t -> {
                t.add("Stay tuned").row();
                t.add("敬请期待").row();
            }).pad(50);
        }
    }
}
