package tjTool.world.blocks.production;

import arc.Core;
import arc.Events;
import arc.func.Boolc;
import arc.func.Boolp;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Interp;
import arc.math.Mathf;
import arc.scene.Group;
import arc.scene.actions.Actions;
import arc.scene.style.TextureRegionDrawable;
import arc.scene.ui.Button;
import arc.scene.ui.Image;
import arc.scene.ui.layout.Table;
import arc.struct.EnumSet;
import arc.util.Strings;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.game.EventType;
import mindustry.gen.*;
import mindustry.graphics.Layer;
import mindustry.graphics.Lod;
import mindustry.graphics.Pal;
import mindustry.logic.LAccess;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.ui.Bar;
import mindustry.ui.Styles;
import mindustry.world.blocks.heat.HeatConsumer;
import mindustry.world.meta.BlockFlag;
import mindustry.world.meta.Stat;
import tjTool.widgets.TjBar;
import tjTool.world.blocks.TjBlock;
import tjTool.world.consumers.*;

import static arc.util.Strings.autoFixed;
import static mindustry.Vars.*;
import static mindustry.world.meta.StatValues.withTooltip;
import static tjTool.core.TjStat.multiConsumersConfig;
import static tjTool.core.TjVars.halfSize;
import static tjTool.dialogs.TjSettingTable.buttonDrop;
import static tjTool.widgets.TjTable.*;
import static tjTool.world.LazyButton.*;
import static tjTool.world.LazyGetter.*;
import static tjTool.world.Range.*;

public class MultiCrafter extends TjBlock {
    public static boolean showConsPower = false;
    public static boolean showConsHeat = true;
    public static boolean showCraftTime = false;

    public MultiConsumer multiConsumers;
    public boolean dumpExtraLiquid = true;
    public Effect craftEffect = Fx.none;
    public Effect updateEffect = Fx.none;
    public float updateEffectChance = 0.04f;
    public float updateEffectSpread = 4f;
    public float warmupSpeed = 0.019f;

    public MultiCrafter(String name) {
        super(name);
        update = true;
        sync = true;
        drawArrow = false;
        saveConfig = true;
        deselectOnDoubleTap = true;
        ambientSound = Sounds.loopMachine;
        ambientSoundVolume = 0.03f;
        flags = EnumSet.of(BlockFlag.factory);
    }

    @Override
    protected void config() {
        super.config();
        config(Integer.class, (BuildType build, Integer v) -> {
            build.currentConsumer = checkConsumer(v);
            build.progress = 0;
        });
    }

    protected int checkConsumer(int index) {
        return 0 <= index && index < multiConsumers.consumers.length ? index : 0;
    }

    @Override
    public void init() {
        multiConsumers.init();
        super.init();
        hasItems = multiConsumers.hasItems;
        hasLiquids = multiConsumers.hasLiquids;
        outputsLiquid = multiConsumers.outputsLiquid;
        hasConsumers = multiConsumers.hasConsumers();
        configurable = multiConsumers.consumers.length > 1;
        itemFilter = multiConsumers.itemFilter;
        liquidFilter = multiConsumers.liquidFilter;
        hasPower = multiConsumers.hasPower;
        itemCapacity = multiConsumers.itemCapacity;
        if (hasPower) consumePowerDynamic((BuildType building) -> building.currentConsumer().usage);
    }

    @Override
    public void setStats() { // TODO 这部分 ui 过于紧凑了, 需要使用更合适的布局方式.
        super.setStats();
        stats.add(multiConsumersConfig, multiConsumersConfig(multiConsumers));
        if (multiConsumers.hasOption()) stats.add(Stat.booster, table -> table.row().table(Tex.paneLeft, t -> {
            for (var c : multiConsumers.optionalConsumers) {
                for (var v : c.input.items) withTooltip(stack(t, v).get(), v.item, true);
                for (var v : c.input.liquids) withTooltip(stack(t, v).get(), v.liquid, true);
                t.add(Core.bundle.format("stat.efficiency", c.efficiency * 100)).expandX().right().row();
            }
        }).marginLeft(30).growX().padTop(5).padBottom(5));
    }

    @Override
    public void setBars() {
        super.setBars();
        removeBar("items");
        removeBar("liquid");
        if (multiConsumers.hasPower) addBar("power", TjBar.powerBar);
        if (multiConsumers.hasHeat) addBar("heat", (BuildType building) -> new Bar(
                () -> Core.bundle.format("bar.heatpercent", (int) (building.heat + 0.01f), (int) (building.efficiencyScale() * 100 + 0.01f)),
                () -> Pal.lightOrange,
                () -> building.currentConsumer().consHeat() ? building.heat / building.currentConsumer().heatRequirement : 1));
        forEach(multiConsumers.consumers, c -> {
            forEach(c.input.liquids, stack -> addLiquidBar(stack.liquid));
            forEach(c.output.liquids, stack -> addLiquidBar(stack.liquid));
        });
        if (multiConsumers.hasOption()) forEach(multiConsumers.optionalConsumers, c ->
                forEach(c.input.liquids, stack -> addLiquidBar(stack.liquid)));
        addBar("progress", (BuildType building) -> new Bar(
                () -> Iconc.crafting + " " + (int) (building.progress() * 100) + " %" + (building.efficiency > 0 ? ("  [coral]" + Strings.fixed(building.currentConsumer().craftTime / 60 / building.efficiency / building.timeScale() * (1 - building.progress()), 2) + "[]s") : ""),
                () -> Pal.ammo,
                building::progress));
    }

    @Override
    public boolean outputsItems() {
        return multiConsumers.outputsItems;
    }

    public class BuildType extends TjBlock.BuildType implements HeatConsumer {
        public int currentConsumer = 0;
        public int option = -1;
        public float[] sideHeat = new float[4];
        public float heat = 0f;
        public float progress;
        public float totalProgress;
        public float warmup;

        public SingleConsumer currentConsumer() {
            return multiConsumers.consumers[currentConsumer];
        }

        @Override
        public int getMaximumAccepted(Item item) {
            return currentConsumer().input.itemFilter[item.id] ? multiConsumers.capacities[item.id] : 0;
        }

        @Override
        public boolean acceptLiquid(Building source, Liquid liquid) {
            return hasLiquids && multiConsumers.acceptLiquid(currentConsumer, liquid);
        }

        public void craft() {
            multiConsumers.trigger(currentConsumer, option, this);
            for (var c : currentConsumer().output.items) forRange(c.amount, ignore -> offload(c.item));
            if (wasVisible) craftEffect.at(x, y);
            progress %= 1f;
        }

        public void dumpOutputs() {
            var cc = currentConsumer();
            if (timer(timerDump, dumpTime / timeScale))
                for (var c : multiConsumers.consumers) for (var v : c.output.items)
                    if (!cc.input.itemFilter[v.item.id]) dump(v.item);
            for (var c : multiConsumers.consumers) for (var v : c.output.liquids)
                if (!cc.input.liquidFilter[v.liquid.id]) dumpLiquid(v.liquid, 2f, -1);
        }

        @Override
        public float progress() {
            return Mathf.clamp(progress);
        }

        @Override
        public float totalProgress() {
            return totalProgress;
        }

        @Override
        public float warmup() {
            return warmup;
        }

        @Override
        public float efficiencyScale() {
            var cc = currentConsumer();
            return cc.consHeat() ? Mathf.clamp(heat / cc.heatRequirement) : 1;
        }

        @Override
        public boolean shouldConsume() {
            var cc = currentConsumer();
            for (var v : cc.output.items) if (items.get(v.item) + v.amount > itemCapacity) return false;
            boolean allFull = cc.output.liquids.length > 0;
            for (var v : cc.output.liquids) if (liquids.get(v.liquid) < liquidCapacity - 1e-3f) allFull = false;
            else if (!dumpExtraLiquid) return false;
            if (allFull) return false;
            return super.shouldConsume() && !(cc.consHeat() && heat == 0);
        }

        @Override
        public void updateConsumption() {
            if (cheating()) {
                potentialEfficiency = Mathf.num(enabled && productionValid());
                efficiency = optionalEfficiency = shouldConsume() ? potentialEfficiency : 0;
                shouldConsumePower = true;
                updateEfficiencyMultiplier();
                return;
            }
            if (!enabled) {
                potentialEfficiency = efficiency = optionalEfficiency = 0;
                shouldConsumePower = false;
                return;
            }
            multiConsumers.efficiency(this, currentConsumer, option -> this.option = option);
            updateEfficiencyMultiplier();
            if (efficiency > 0) multiConsumers.update(currentConsumer, option, this);
        }

        @Override
        public void updateTile() {
            heat = calculateHeat(sideHeat);
            var cc = currentConsumer();
            if (efficiency > 0) {
                progress += getProgressIncrease(cc.craftTime);
                warmup = Mathf.approachDelta(warmup, cc.consHeat() ? Mathf.clamp(heat / cc.heatRequirement) : 1, warmupSpeed);

                // continuously output based on efficiency
                float inc = getProgressIncrease(1f);
                for (var c : cc.output.liquids)
                    handleLiquid(this, c.liquid, Math.min(c.amount * inc, liquidCapacity - liquids.get(c.liquid)));

                if (wasVisible && Mathf.chanceDelta(updateEffectChance))
                    updateEffect.at(x + Mathf.range(size * updateEffectSpread), y + Mathf.range(size * updateEffectSpread));
            } else warmup = Mathf.approachDelta(warmup, 0f, warmupSpeed);

            totalProgress += warmup * Time.delta;

            if (progress >= 1f) craft();
            dumpOutputs();
        }

        protected void addButton(Table table, TextureRegionDrawable icon, Boolp isChecked, Boolc setChecked) {
            table.add(lazyButton(icon, isChecked, v -> {
                setChecked.get(v);
                rebuildConfigFrag();
            }));
        }

        @Override
        public void buildConfigFrag(Table table) {
            var image = new Image(Tex.pane) { int c; };
            table.background(Tex.paneLeft);
            table.table(info -> {
                info.left().defaults().size(uiSize);
                info.button(Icon.info, Styles.clearNonei, iconSize, () -> {
                    ui.content.show(block);
                    Events.fire(new EventType.BlockInfoEvent());
                });
                addButton(info, Icon.power, () -> showConsPower, v -> showConsPower = v);
                addButton(info, Icon.waves, () -> showConsHeat, v -> showConsHeat = v);
                addButton(info, Icon.rightOpen, () -> showCraftTime, v -> showCraftTime = v);
            }).growX().padBottom(10).row();
            table.stack(
                    new Table(t -> t.add(image).growX().height(uiSize).padTop(!buttonDrop.getBool() ? uiSize * currentConsumer : 0)).top(),
                    new Table(t -> {
                        t.marginLeft(10).marginRight(10);
                        for (var consumer : multiConsumers.consumers) {
                            t.table(input -> {
                                input.left();
                                for (var v : consumer.input.items) stack(input, v);
                                for (var v : consumer.input.liquids) stack(input, v);
                                if (showConsPower && consumer.consPower()) stack(input, new Image(Icon.power), autoFixed(consumer.usage * 60f, 3) + "[gray]/s[]", Pal.accent);
                                if (showConsHeat && consumer.consHeat()) stack(input, new Image(Icon.waves), String.valueOf((int) consumer.heatRequirement), Pal.remove);
                            }).growX();
                            t.image(Icon.rightOpen).padLeft(10).padRight(10);
                            if (showCraftTime) {
                                t.add(autoFixed(consumer.craftTime / 60f, 3) + "[gray]s[]");
                                t.image(Icon.rightOpen).padLeft(10).padRight(10);
                            }
                            t.table(output -> {
                                output.right();
                                for (var v : consumer.output.items) stack(output, v);
                                for (var v : consumer.output.liquids) stack(output, v);
                            }).growX().row();
                        }
                    }),
                    new Table(t -> forEach(multiConsumers.consumers, (i, consumer) -> t.add(new Button(style) {{
                        clicked(() -> {
                            if (currentConsumer != i) configure(i);
                        });
                        update(() -> {
                            if (!(currentConsumer == i && image.c != i)) return;
                            image.c = i;
                            image.clearActions();
                            image.actions(Actions.moveTo(x, y, 0.2f, Interp.fastSlow));
                        });
                    }}).tooltip(tip -> {
                        tip.background(Tex.paneLeft).marginLeft(20);
                        tip.table(input -> {
                            input.left();
                            for (var v : consumer.input.items) stack(input, v);
                            for (var v : consumer.input.liquids) stack(input, v);
                            if (consumer.consPower()) stack(input, new Image(Icon.power), autoFixed(consumer.usage * 60f, 3) + "[gray]/s[]", Pal.accent);
                            if (consumer.consHeat()) stack(input, new Image(Icon.waves), String.valueOf((int) consumer.heatRequirement), Pal.remove);
                        }).growX();
                        tip.image(Icon.rightOpen).padLeft(10).padRight(10);
                        tip.add(autoFixed(consumer.craftTime / 60f, 3) + "[gray]s[]");
                        tip.image(Icon.rightOpen).padLeft(10).padRight(10);
                        tip.table(output -> {
                            output.right();
                            for (var v : consumer.output.items) stack(output, v);
                            for (var v : consumer.output.liquids) stack(output, v);
                        }).growX();
                    }).growX().height(uiSize).row()))
            ).growX().row();
        }

        @Override
        public void displayConsumption(Table table) {
            MultiConsumer.last = -1;
            table.update(() -> {
                if (MultiConsumer.last != currentConsumer) {
                    MultiConsumer.last = currentConsumer;
                    currentConsumer().displayConsumption(apply(table, Group::clear).left(), this);
                }
            });
        }

        @Override
        public void drawStatus() {
            float multiplier = block.isMultiblock() ? 1 : 0.64f;
            float offset = (block.size - multiplier) * halfSize;
            float cx = x + offset;
            float cy = y - offset;
            Draw.z(Layer.power + 1);
            Draw.color(Pal.gray, Lod.alpha2);
            Fill.square(cx, cy, 2.5f * multiplier, 45);
            Draw.color(status().color, Lod.alpha2);
            Fill.square(cx, cy, 1.5f * multiplier, 45);
            Draw.color();
        }

        @Override
        public float[] sideHeat() {
            return sideHeat;
        }

        @Override
        public float heatRequirement() {
            return currentConsumer().heatRequirement;
        }

        @Override
        public Object config() {
            return currentConsumer;
        }

        @Override
        public void control(LAccess type, double p1, double p2, double p3, double p4) {
            if (type == LAccess.config) configured(null, (int) p1);
            else super.control(type, p1, p2, p3, p4);
        }

        @Override
        public double sense(LAccess sensor) {
            if (sensor == LAccess.heat) return heat;
            return super.sense(sensor);
        }

        @Override
        public Object senseObject(LAccess sensor) {
            // TODO How to return a int number?
            if (sensor == LAccess.config) return content.item(currentConsumer);
            return super.senseObject(sensor);
        }

        @Override
        public void write(Writes write) {
            super.write(write);
            write.b(currentConsumer);
            write.f(progress);
            write.f(warmup);
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            currentConsumer = checkConsumer(read.b());
            progress = read.f();
            warmup = read.f();
        }
    }
}
