package tjTool.world.blocks.sandbox;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.scene.ui.layout.Table;
import arc.util.Time;
import arc.util.io.Reads;
import mindustry.ctype.UnlockableContent;
import mindustry.entities.effect.MultiEffect;
import mindustry.game.Team;
import mindustry.gen.Icon;
import mindustry.gen.Tex;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.type.UnitType;
import mindustry.world.Block;
import tjTool.core.*;
import tjTool.world.graphics.TjDraw;

import static mindustry.Vars.*;
import static tjTool.widgets.TjTable.*;
import static tjTool.core.TjVars.*;
import static tjTool.world.LazyGetter.*;
import static tjTool.world.Range.*;

public class Beacon extends SandboxBlock {
    public static final TextureRegion[] teamIcons = new TextureRegion[4];

    public Beacon(String name) {
        super(name);
        size = 5;
        configurable = true;
        placeEffect = new MultiEffect(placeEffect, TjEffect.place);
    }

    @Override
    protected void config() {
        config(Item.class, (BuildType build, Item v) -> build.config(v, c(v)));
        config(Liquid.class, (BuildType build, Liquid v) -> build.config(v, c(v)));
        config(Block.class, (BuildType build, Block v) -> build.config(v, null));
        config(UnitType.class, (BuildType build, UnitType v) -> build.config(v, null));
        configClear((BuildType build) -> build.config(null, null));
    }

    @Override
    public void load() {
        super.load();
        forRange(4, i -> teamIcons[i] = Core.atlas.find("team-" + Team.baseTeams[i]));
    }

    public class BuildType extends SandboxBlock.BuildType {
        public UnlockableContent uContent;
        public Color color;
        public Layout layout = new Layout(this).with(
                new Page(Icon.box).with(Selection.unlockableContent(content.items()::as, () -> uContent)),
                new Page(Icon.liquid).with(Selection.unlockableContent(content.liquids()::as, () -> uContent)),
                new Page(Icon.crafting).with(Selection.unlockableContent(content.blocks().select(BaseSource::canProduce)::as, () -> uContent)),
                new Page(Icon.units).with(Selection.unlockableContent(content.units().select(BaseSource::canProduce)::as, () -> uContent)));

        public TextureRegion getIcon() {
            return uContent != null ? uContent.uiIcon : (team.id < 4 ? teamIcons[team.id] : null);
        }

        public Color getColor() {
            return color != null ? color : team.color;
        }

        @Override
        public void draw() {
            super.draw();
            TjDraw.beacon(2);
            TjDraw.beacon(this, getColor(), getIcon());
            float f = (Time.time / 100f) % 1f;
            TjDraw.beacon(x, y, (size * halfSize) * f, getColor(), 1 - f);
        }

        @Override
        public void updateTile() {
            if (Mathf.chanceDelta(size * 0.02)) TjEffect.rising.at(x, y, size, getColor());
        }

        @Override
        public void buildConfiguration(Table table) {
            super.buildConfiguration(table);
            layout.build(block, table.background(Tex.pane), false);
        }

        public void config(UnlockableContent content, Color c) {
            uContent = content;
            color = c;
        }

        @Override
        public Object config() {
            return uContent;
        }

        @Override
        public void read(Reads read, byte revision) {
            let(uContent, it -> {
                if (it instanceof Item item) color = item.color;
                else if (it instanceof Liquid liquid) color = liquid.color;
            });
        }
    }
}
