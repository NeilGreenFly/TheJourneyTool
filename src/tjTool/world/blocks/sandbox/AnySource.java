package tjTool.world.blocks.sandbox;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.scene.style.Drawable;
import arc.scene.style.TextureRegionDrawable;
import arc.scene.ui.layout.Table;
import arc.util.Eachable;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.entities.Units;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Icon;
import mindustry.gen.Tex;
import mindustry.io.TypeIO;
import mindustry.type.UnitType;
import mindustry.ui.Styles;
import mindustry.world.Block;
import mindustry.world.blocks.defense.BuildTurret;
import mindustry.world.blocks.defense.turrets.BaseTurret;
import mindustry.world.meta.BlockGroup;

import static mindustry.Vars.*;
import static mindustry.graphics.Layer.*;
import static tjTool.widgets.TjTable.*;
import static tjTool.world.LazyButton.*;
import static tjTool.world.LazyGetter.*;

/**
 * 邻接源现已并入任意源, 原邻接源已被移除, 但可能会因其他测试重新加入, 不过这只会是暂时的.<p>
 * 我们仍然希望可以将弹药源也合并到这个类中, 但是由于一些基本的属性差异以及操作方式的缺失, 这个计划未能实现. 
 * 这并非一方不能兼容另一方导致的, 如果只是为了合并而合并, 我们可以让任意源具有方向, 这样即可将弹药源一起并入功能分支. 
 * 但显然绝大部分情况下 (事实上是所有情况下) 任意源和邻接源都不需要方向, 如果只是为了兼容弹药源这是没有必要的. 
 * 因此我们更需要的是一种更灵活的转换方式, 这对于各方面来说都会是必要的.<p>
 * 另外的, 弹药源存在一些设计缺失, 比如我们或许应该阻止凭空放置弹药源 (即没有面向且邻接炮台时) , 目前该方案仍在评估, 条件允许时我们会考虑补充.<p>
 * 不过如今我们决定将弹药源更名为定向源, 并进一步完善其功能, 使其逐渐成为任意源的下位替代, 这或许会是一个还算不错的分支.
 */
public class AnySource extends BaseSource {
    public static final int tagNone = 0;
    public static final int tagAll = 31;
    public static final int tagItem = 1;
    public static final int tagLiquid = 2;
    public static final int tagPower = 4;
    public static final int tagPayload = 8;
    public static final int tagHeat = 16;

    public TextureRegion regionDisabled;
    public TextureRegion regionError;

    public AnySource(String name) {
        super(name);
        solid = false;
        hasLiquids = true;
        outputsLiquid = true;
        liquidCapacity = 1f;
    }

    @Override
    protected void config() {
        super.config();
        config(boolean[].class, (BuildType build, boolean[] v) -> { // TODO @历史遗留
            if (v.length != 5) return;
            build.setBits(tagItem, v[0]);
            build.setBits(tagLiquid, v[1]);
            build.setBits(tagPower, v[2]);
            build.setBits(tagHeat, v[3]);
            build.setBits(tagPayload, v[4]);
        });
        config(Integer.class, (BuildType build, Integer v) -> build.bits = v);
        config(UnitType.class, (BuildType build, UnitType v) -> {
            lastConfig = null;
            if (v.useUnitCap && build.team.data().countType(v) >= Units.getCap(build.team)) {
                Fx.unitCapKill.at(build);
                return;
            }
            Fx.spawn.at(build);
            if (net.client()) return;
            var u = v.spawn(build.team, build.x, build.y, 90);
            if (build.commandPos != null && u.isCommandable()) u.command().commandPosition(build.commandPos);
        });
    }

    @Override
    public void setStats() {
        super.setStats();
    }

    @Override
    public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list) {
        if (plan.config instanceof Integer config)
            Draw.rect(config > 0 ? region : regionDisabled, plan.drawx(), plan.drawy());
        else Draw.rect(region, plan.drawx(), plan.drawy());
    }

    @Override
    public void load() {
        super.load();
        regionDisabled = atlasFind("void");
        regionError = atlasFind("error");
    }

    @Override
    public boolean outputsItems() {
        return true;
    }

    @Override
    public boolean canReplace(Block other) {
        return other.alwaysReplace || !other.privileged && other.replaceable && (other != this || (rotate && quickRotate)) &&
                ((group != BlockGroup.none && (other.group == BlockGroup.transportation || other.group == BlockGroup.liquids)) || other == this) &&
                (size == other.size || (size >= other.size && ((subclass != null && subclass == other.subclass) || group.anyReplace)));
    }

    public class BuildType extends BaseSource.BuildType {
        public int bits = tagAll;
        private boolean shouldUpdate;
        private boolean warning;
        public Layout layout = new Layout(this).with(
                new Page(Icon.wrench).with(new EmptyContent<>(table -> {
                    table.table(it -> {
                        it.defaults().pad(5);
                        addButton(it, Icon.box, tagItem, Blocks.itemSource);
                        addButton(it, Icon.liquid, tagLiquid, Blocks.liquidSource);
                        addButton(it, Icon.power, tagPower, Blocks.powerSource);
                        addButton(it, Icon.waves, tagHeat, Blocks.heatSource);
                        addButton(it, Icon.units, tagPayload, Blocks.payloadSource);
                        it.button(Icon.logic, Styles.clearNonei, () -> configAll(bits != tagAll ? tagAll : tagNone)).size(uiSize).tooltip("@addall", true);
                    }).row();
                    table.add(lazyButton(Icon.cancel, () -> true, ignore -> configAll(Blocks.air))).size(uiSize)
                            .tooltip("@stance.stop", true).pad(5).right().visible(() -> commandPos != null);
                })),
                new Page(Icon.units).with(
                        new EmptyContent<>(table -> table.background(Styles.black6).label(() -> "Create a unit above").height(uiSize)),
                        Selection.unlockableContent(content.units().select(BaseSource::canProduce)::as, () -> null))
        );

        private void addButton(Table table, TextureRegionDrawable icon, int tag, Block block) {
            table.add(lazyButton(icon, () -> getBits(tag), v -> configAll(() -> setBits(tag, v)))).size(uiSize).tooltip(tip -> {
                tip.background(Tex.paneLeft).image(block.uiIcon).size(iconSize).padLeft(5).padRight(10);
                tip.label(() -> block.localizedName + "    " + Core.bundle.get(getBits(tag) ? "mod.enabled" : "mod.disabled") + "[]\n" + block.description);
            });
        }

        public boolean getBits(int tag) {
            return (bits & tag) > 0;
        }

        public void setBits(int tag, boolean enable) {
            if (enable) bits |= tag;
            else bits &= ~tag;
        }

        public boolean getStatus() {
            return enabled && getBits(tagAll);
        }

        @Override
        public void draw() {
            Draw.rect(!error ? getStatus() ? region : regionDisabled : regionError, x, y);
            Draw.reset();
            drawSelecting();
            if (warning) {
                Draw.z(overlayUI);
                drawPlaceText(bundle("warning"), tile, false);
            }
        }

        @Override
        public void onProximityUpdate() {
            warning = proximity.contains(other -> other instanceof BaseTurret.BaseTurretBuild && !(other instanceof BuildTurret.BuildTurretBuild));
            shouldUpdate = proximity.contains(other -> !(other instanceof BaseSource.BuildType));
        }

        @Override
        public void tryUpdateTile() {
            if (!(shouldUpdate && getStatus())) return;
            // 或许我并不需要这个...但是对于传送带这类具有缓动处理的却需要
            if (getBits(tagItem)) content.items().each(this::offload);
            if (getBits(tagLiquid)) {
                content.liquids().each(liquid -> liquids.set(liquid, outputCount));
                dumpLiquid();
                liquids.clear();
            }
            proximity.each(this::checkBuild, other -> {
                if (getBits(tagItem) && other.block.hasItems) content.items().each(
                        item -> other.acceptItem(this, item),
                        item -> other.handleStack(item, other.acceptStack(item, outputCount, this), this));
                // 这部分通常是不安全的, 以及液体的交互方式与物品略有不同, 因此这个处理并不重要.
                // if (outputLiquid && other.block.hasLiquids) content.liquids().each(
                //         liquid -> other.acceptLiquid(this, liquid),
                //         liquid -> other.liquids.set(liquid, Math.max(other.block.liquidCapacity, other.liquids.get(liquid))));
                if (!getBits(tagPayload)) return;
                if (other.block.acceptsPayload) content.blocks().each(BaseSource::canProduce,
                        v -> payloadPool(v, team, BaseSource.dumpPayload(this, other)));
                if (other.block.acceptsUnitPayloads) content.units().each(BaseSource::canProduce,
                        v -> payloadPool(v, team, BaseSource.dumpPayload(this, other)));
            });
        }

        @Override
        protected void catchUpdateTile(Exception e) {
            super.catchUpdateTile(e);
            configured(null, config());
        }

        @Override
        public float getPowerProduction() {
            return getBits(tagPower) ? super.getPowerProduction() : 0;
        }

        @Override
        public float heat() {
            return getBits(tagHeat) ? super.heat() : 0;
        }

        @Override
        public void buildConfigFrag(Table table) {
            if (error) return;
            table.table(Tex.pane, frame -> layout.build(block, frame, false));
        }

        @Override
        public void displayConsumption(Table table) {
            table.background(Tex.scroll).left().defaults().size(iconSize).padRight(5);
            displayConsumption(table, Icon.box, tagItem);
            displayConsumption(table, Icon.liquid, tagLiquid);
            displayConsumption(table, Icon.power, tagPower);
            displayConsumption(table, Icon.waves, tagHeat);
            displayConsumption(table, Icon.units, tagPayload);
        }

        private void displayConsumption(Table table, Drawable icon, int tag) {
            table.image(icon).update(v -> v.color.set(validDarkGray(getBits(tag))));
        }

        @Override
        public Object config() {
            return !error ? bits : tagNone;
        }

        @Override
        public byte version() {
            return 3;
        }

        @Override
        public void write(Writes write) {
            super.write(write);
            write.i(bits);
            TypeIO.writeVecNullable(write, commandPos);
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            if (revision == 0) {
                read.i(); // status
            } else if (revision == 1) {
                read.i(); // status
                commandPos = TypeIO.readVecNullable(read);
            } else if (revision == 2) {
                setBits(tagItem, read.bool());
                setBits(tagLiquid, read.bool());
                setBits(tagPower, read.bool());
                setBits(tagHeat, read.bool());
                setBits(tagPayload, read.bool());
                commandPos = TypeIO.readVecNullable(read);
            } else if (revision == 3) {
                bits = read.i();
                commandPos = TypeIO.readVecNullable(read);
            }
        }
    }
}
