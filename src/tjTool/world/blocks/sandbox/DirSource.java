package tjTool.world.blocks.sandbox;

import arc.Core;
import arc.Events;
import arc.func.Boolf;
import arc.func.Cons;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.scene.event.Touchable;
import arc.scene.style.Drawable;
import arc.scene.style.TextureRegionDrawable;
import arc.scene.ui.Image;
import arc.scene.ui.ImageButton;
import arc.scene.ui.layout.Cell;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import arc.util.Nullable;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.content.Blocks;
import mindustry.ctype.UnlockableContent;
import mindustry.game.EventType;
import mindustry.gen.Building;
import mindustry.gen.Icon;
import mindustry.gen.Tex;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.input.InputHandler;
import mindustry.io.TypeIO;
import mindustry.logic.LAccess;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.type.LiquidStack;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.BaseDialog;
import mindustry.world.Block;
import mindustry.world.blocks.ControlBlock;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.consumers.*;
import mindustry.world.draw.*;
import mindustry.world.modules.*;
import tjTool.ui.DynamicTable;
import tjTool.ui.widgets.GridTable;
import tjTool.ui.window.BarWindow;
import tjTool.ui.window.Window;
import tjTool.world.TjStat;
import tjTool.world.graphics.*;

import static mindustry.Vars.*;
import static tjTool.TjVars.*;
import static tjTool.ui.widgets.TjTable.*;
import static tjTool.world.LazyButton.*;
import static tjTool.world.LazyGetter.*;
import static tjTool.world.Range.*;

public class DirSource extends BaseSource {
    public static boolean shown = true;

    public Color colorFrom = Color.valueOf("#D2F0FF");
    public Color colorTo = Color.valueOf("#CBA3FF");

    public DirSource(String name) {
        super(name);
        rotate = true;
    }

    @Override
    protected void beforeConfig() {
        super.beforeConfig();
        serializeConfig = true;
    }

    @Override
    protected DrawBlock defaultDrawer() {
        return new DrawMulti(new DrawDefault(), new DrawHeatOutput());
    }

    @Override
    public void setStats() {
        super.setStats();
        stats.add(TjStat.config, table -> {
            table.row();
            addStats(table, Icon.turret.getRegion(), "ammo");
            addStats(table, Icon.star.getRegion(), "boost");
            addStats(table, Icon.download.getRegion(), "consumes");
            addStats(table, Icon.effect.getRegion(), "overdrive");
        });
    }

    private void addStats(Table table, TextureRegion region, String str) {
        TjStat.newConfigStats(table, region, bundle(str = "config-" + str), bundle(str + "-description"));
    }

    public class BuildType extends BaseSource.BuildType {
        public final Seq<UnlockableContent> ammoSeq = new Seq<>();
        public final Seq<Liquid> coolantSeq = new Seq<>();
        public final Seq<UnlockableContent> consumeSeq = new Seq<>();
        public final float[] overdrives = new float[]{1.5f, 2.25f, 2.5f};
        public @Nullable Building targetBuild = null;
        public @Nullable UnlockableContent ammo = null;
        public @Nullable Liquid coolant = null;
        public int overdrive = -1;
        public float heat;
        private float length;
        private @Nullable Window window;

        public Layout layout = new Layout(this).with(
                new Page(Icon.wrench).with(Selection.unlockableContent(() -> content.blocks().select(block -> targetBuild instanceof BaseTurret.BaseTurretBuild && block instanceof BaseTurret && block.size == getTarget().size).as(), this::getTarget)), // use ::as will throw NullPointerException.
                new Page(Icon.link).with(new EmptyContent<>(table -> {
                    BaseDialog dialog = new BaseDialog("@openlink");
                    dialog.cont.label(() -> "即将打开链接").center().row();
                    dialog.cont.button("QQ Group: 1078329722", Icon.link, Styles.grayt, () -> Core.app.openURI("https://qm.qq.com/q/ZfZKpzUzaU"))
                            .tooltip("@openlink", true).margin(8f).size(300f, 50f).pad(10f).row();
                    dialog.cont.label(() -> "由于拦截不良账号的需要，在入群申请中请输入答案: [sky]DeepSpace[]").padTop(50f).center().row();
                    dialog.cont.label(() -> "不仅仅是BUG, 如果您有新的[accent]需求[]或[accent]想法[], 也可以向我们提交它们!").padTop(50f).center().row();
                    dialog.addCloseButton();
                    table.label(() -> "遇到了[accent]BUG[]? 向我们提交它们!").padTop(20f).center().row();
                    table.button("Submit", Icon.link, Styles.grayt, dialog::show)
                            .tooltip("@openlink", true).margin(8f).size(300f, 50f).pad(10f);
                })));

        public Block getTarget() {
            return checkBuild(targetBuild) ? targetBuild.block : null;
        }

        public boolean getTarget(Boolf<Block> by) {
            return checkBuild(targetBuild) && by.get(targetBuild.block);
        }

        public void drawItemSelections(Building building, UnlockableContent... selections) {
            float dx = building.x - building.block.size * halfSize;
            float dy = building.y + building.block.size * halfSize;
            float h = iconSmall / 4;
            for (var selection : selections) if (selection != null) {
                float s = h * selection.fullIcon.ratio();
                Draw.mixcol(Color.darkGray, 1);
                Draw.rect(selection.fullIcon, dx, dy - 1, s, h);
                Draw.reset();
                Draw.rect(selection.fullIcon, dx, dy, s, h);
                dy -= h + 1;
            }
        }

        private void updateLength() {
            length = Mathf.lerp(length, commandPos == null ? 8 : 2, 0.1f);
        }

        @Override
        public void draw() {
            super.draw();
            Draw.z(Layer.blockAdditive);
            TjDraw.overdrive(this, colorFrom, colorTo, heat);
            if (checkBuild(targetBuild)) TjDraw.overdrive(targetBuild, TjColor.phaseColor, heat);
            updateLength();
        }

        @Override
        public void drawSelect() {
            super.drawSelect();
            let(targetBuild, it -> {
                TjDraw.drawPlace(getTarget(), it.tile.x, it.tile.y, length, true);
                drawItemSelection(getTarget());
                drawItemSelections(it, ammo, coolant);
            });
        }

        @Override
        public void drawConfigure() {
            super.drawConfigure();
            drawSelect();
        }

        public void onConfig(boolean clear) {
            let(targetBuild, it -> {
                let(it.items, ItemModule::clear);
                let(it.liquids, LiquidModule::clear);
                if (it instanceof Turret.TurretBuild then) {
                    then.ammo.clear();
                    then.totalAmmo = 0;
                    if (clear) then.reloadCounter = 0;
                }
            });
        }

        @Override
        public void onProximityUpdate() {
            ammoSeq.clear();
            coolantSeq.clear();
            if (!checkBuild(targetBuild = front())) {
                deselect();
                let(window, Window::destroy);
                targetBuild = null;
                ammo = null;
                coolant = null;
                overdrive = -1;
                commandPos = null;
                return;
            }
            var target = getTarget();
            consumeSeq.clear();
            if (target.hasItems) content.items().each(target::consumesItem, consumeSeq::add);
            if (target.hasLiquids) content.liquids().each(target::consumesLiquid, consumeSeq::add);
            if (target instanceof BaseTurret baseTurret) {
                let(baseTurret.coolant, it -> content.liquids().each(it::consumes, coolantSeq::add));
                switch (target) {
                    case ItemTurret it -> ammoSeq.addAll(it.ammoTypes.keys());
                    case LiquidTurret it -> ammoSeq.addAll(it.ammoTypes.keys());
                    case ContinuousLiquidTurret it -> ammoSeq.addAll(it.ammoTypes.keys());
                    default -> {}
                }
            }
            ammoSeq.each(consumeSeq::remove);
            coolantSeq.each(consumeSeq::remove);
        }

        public void dumpTo(Building to, Item it) {
            if (to.acceptItem(this, it))
                to.handleStack(it, to.acceptStack(it, outputCount, this), this);
        }

        public void dumpTo(Building to, Liquid it) {
            if (to.acceptLiquid(this, it))
                to.handleLiquid(this, it, to.block.liquidCapacity - to.liquids.get(it));
        }

        public void dumpTo(Building to, UnlockableContent it) {
            if (it instanceof Item then) dumpTo(to, then);
            else if (it instanceof Liquid then) dumpTo(to, then);
        }

        @Override
        protected void tryUpdateTile() {
            heat = Mathf.lerpDelta(heat, Mathf.num(overdrive > -1), 0.08f);
            if (targetBuild == null) return;

            if (targetBuild instanceof ItemTurret.ItemTurretBuild it) {
                if (it.ammo.size == 1) it.ammo.first().amount = it.totalAmmo = ((ItemTurret) it.block).maxAmmo;
                else it.ammo.clear();
            }

            consumeSeq.each(it -> dumpTo(targetBuild, it));
            let(ammo, it -> dumpTo(targetBuild, it));
            let(coolant, it -> dumpTo(targetBuild, it));
            if (overdrive > -1) targetBuild.applyBoost(overdrives[overdrive], 61);
            if (getTarget().acceptsPayload) content.blocks().each(BaseSource::canProduce,
                    v -> payloadPool(v, team, BaseSource.dumpPayload(this, targetBuild)));
            if (getTarget().acceptsUnitPayloads) content.units().each(BaseSource::canProduce,
                    v -> payloadPool(v, team, BaseSource.dumpPayload(this, targetBuild)));

            if (targetBuild instanceof Turret.TurretBuild && commandPos != null)
                targetBuild.control(LAccess.shoot, commandPos.x / tilesize, commandPos.y / tilesize, 1, 0);
        }

        private void content(Table table) {
            table.top().table(Styles.black3, in -> {
                if (getTarget(BaseTurret.class::isInstance)) {
                    var icon = getTarget() != null ? new TextureRegionDrawable(getTarget().uiIcon) : Icon.turret;
                    var tooltip = getTarget() != null ? getTarget().localizedName : bundle("ammo-config");
                    if (!ammoSeq.any()) {
                        in.image(icon).size(uiSize).tooltip(tooltip, true);
                        in.image(Icon.cancel);
                        in.add();
                    } else singleConfig(in, icon, tooltip, single -> ammoSeq.each(it -> single.add(lazyButton(
                            it.uiIcon, () -> it == ammo, v -> configAll(() -> ammo = v ? it : null)))
                            .tooltip(it.emoji() + it.localizedName, true)),
                            () -> ammo = null, null);
                    in.add(lazyButton(Icon.cancel, () -> true, ignore -> configAll(Blocks.air, true))).size(uiSize)
                            .visible(() -> commandPos != null).tooltip("@stance.stop").row();
                }
                if (coolantSeq.any()) {
                    singleConfig(in, Icon.star, bundle("config-boost"), single -> coolantSeq.each(it -> single.add(lazyButton(
                            it.uiIcon, () -> it == coolant, v -> configAll(() -> coolant = v ? it : null)))
                            .tooltip(getTarget() instanceof ReloadTurret reloadTurret ? it.emoji() + it.localizedName + "\n" + TjStat.boosters(reloadTurret, true, it) : it.localizedName, true)),
                            () -> coolant = null, () -> coolant = coolantSeq.max(v -> v.heatCapacity)).row();
                }
                if (consumeSeq.any()) {
                    singleConfig(in, Icon.download, bundle("config-consumes"), single -> consumeSeq.each(showConsumes(single, getTarget())), null, null).row();
                }
                if (getTarget(it -> it.canOverdrive)) {
                    singleConfig(in, Icon.effect, bundle("config-overdrive"), single -> {
                        single.add(lazyButton(Blocks.overdriveProjector.uiIcon, () -> overdrive == 0, v -> configAll(() -> overdrive = v ? 0 : -1))).tooltip("150%", true);
                        single.add(lazyButton(Blocks.overdriveProjector.uiIcon, () -> overdrive == 1, v -> configAll(() -> overdrive = v ? 1 : -1))).tooltip("225%", true);
                        single.add(lazyButton(Blocks.overdriveDome.uiIcon, () -> overdrive == 2, v -> configAll(() -> overdrive = v ? 2 : -1))).tooltip("250%", true);
                    }, () -> overdrive = -1, () -> overdrive = 2).row();
                }
            }).touchable(Touchable.enabled);
        }

        private Table singleConfig(Table table, Drawable drawable, String tooltip, Cons<Table> builder, @Nullable Runnable reset, @Nullable Runnable favorite) {
            table.image(drawable).size(uiSize).tooltip(tooltip, true);
            table.add(new GridTable(8).by(t -> builder.get(apply(t.background(reset != null ? Styles.black5 : Styles.black3).left(), it -> it.defaults().size(uiSize))))).grow();
            if (reset != null) table.add(lazyButton(Icon.undo, neverChecked, ignore -> configAll(reset))).size(uiSize).tooltip("@table.reset", true);
            if (favorite != null) table.add(lazyButton(Icon.star, neverChecked, ignore -> configAll(favorite))).size(uiSize).tooltip("@table.favorite", true);
            return table;
        }

        /**
         * 摘自{@code TjConfigTable} {@code @deprecated}
         */
        private static Cons<UnlockableContent> showConsumes(Table table, Block block) {
            return content -> {
                if (block == null) return;
                for (var consumer : block.consumers) switch (consumer) {
                    case ConsumeItems it -> {
                        if (!(content instanceof Item v)) continue;
                        if (forFind(it.items, stack -> stack.item == v, stack ->
                                stack(table, stack).tooltip(v.localizedName, true))) return;
                    }
                    case ConsumeLiquid it -> {
                        if (!(content instanceof Liquid v)) continue;
                        if (v == it.liquid) {
                            stack(table, new LiquidStack(it.liquid, it.amount)).tooltip(v.localizedName);
                            return;
                        }
                    }
                    case ConsumeLiquids it -> {
                        if (!(content instanceof Liquid v)) continue;
                        if (forFind(it.liquids, stack -> stack.liquid == v, stack ->
                                stack(table, stack).tooltip(v.localizedName, true))) return;
                    }
                    default -> {}
                }
                stack(table, new Image(content.uiIcon), "").tooltip(content.localizedName);
            };
        }

        private Cell<ImageButton> rebuildButton(Table table) {
            return table.button(shown ? Icon.eyeSmall : Icon.eyeOffSmall, Styles.clearNonei, () -> {
                shown = !shown;
                rebuildConfigFrag();
            }).tooltip(shown ? "@table.shown" : "@table.unshown", true).size(uiSize);
        }

        @Override
        public void buildConfigFrag(Table table) {
            if (targetBuild == null) return;
            DynamicTable.set(table, targetBuild);
            if (!shown) {
                leftList(table, this::rebuildButton);
                table.table(Tex.pane, this::content);
                return;
            }
            table.table(Tex.pane, root -> {
                root.table(frame -> {
                    frame.table(Styles.black6, list -> {
                        list.defaults().size(uiSize);
                        list.button(Icon.info, Styles.clearNonei, () -> {
                            ui.content.show(getTarget());
                            Events.fire(new EventType.BlockInfoEvent());
                        }).tooltip("@info.title", true).row();
                        list.button(Icon.wrench, Styles.clearNonei, () -> {
                            table.background(null).clear();
                            leftList(table, t -> t.button(Icon.undo, Styles.clearNonei, this::rebuildConfigFrag).tooltip("@back", true).size(uiSize));
                            table.table(Tex.pane, t -> layout.build(block, t, false));
                            table.pack();
                        }).tooltip(getTarget(BaseTurret.class::isInstance) ? Core.bundle.format("table.change-turret", getTarget().size) : "...", true).row();
                        rebuildButton(list).row();
                    }).padRight(8).top();
                    frame.image(new TextureRegion(getTarget().uiIcon)).tooltip(getTarget().localizedName, true).size(100f).pad(10f);
                    frame.table(Styles.black6, list -> {
                        list.defaults().size(uiSize);
                        list.button(Icon.tag, Styles.clearNonei, () -> {
                            deselect();
                            let(window, Window::destroy);
                            window = Window.window(top -> {
                                top.image(region).size(iconSize).pad(10);
                                top.add(getTarget().localizedName + ": (" + targetBuild.tile.x + ", " + targetBuild.tile.y + ")").color(Color.gray);
                            }, this::content).applyWith(it -> it
                                    .destroyed(() -> window = null)
                                    .update(() -> destroyedBy(it))
                                    .visible(() -> !ui.paused.isShown()));
                            window.pack();
                            targetBuild.updateTableAlign(window);
                        }).row();
                        list.button(Icon.crafting, Styles.clearNonei, () -> {
                            deselect();
                            new BarWindow().<BarWindow>applyWith(it -> {
                                it.rebuild(targetBuild);
                                it.pack();
                                targetBuild.updateTableAlign(it);
                            });
                        }).row();
                    }).padLeft(8).top();
                    frame.image().color(Pal.gray).width(4).pad(-9, 8, -9, 8).growY();
                    frame.table(this::content).grow().row();
                }).left().row();
                root.image().color(Pal.gray).height(4).pad(8, -9, 8, -9).growX().row();
                root.table(bars -> {
                    bars.defaults().growX().minWidth(300).height(18).pad(4);
                    targetBuild.displayBars(bars);
                }).growX().row();
            }).touchable(Touchable.enabled);
        }

        private void destroyedBy(Window window) {
            if (Window.destroyWhenIsNotGame.get() || dead || !checkBuild(targetBuild)) window.destroy();
        }

        @Override
        public void onCommand(Vec2 target) {
            if (checkBuild(targetBuild) && targetBuild instanceof BaseTurret.BaseTurretBuild)
                super.onCommand(target);
        }

        @Override
        public boolean configureBy(Building building, boolean b) {
            return building instanceof BuildType type && (b || type.getTarget() == getTarget());
        }

        @Override
        public float heat() {
            return checkBuild(targetBuild) ? super.heat() : 0;
        }

        @Override
        public void configAir() {
            super.configAir();
            if (targetBuild instanceof Turret.TurretBuild it)
                it.logicControlTime = 0;
        }

        @Override
        public void configNotAir(Block notAir) {
            if (!(targetBuild instanceof BaseTurret.BaseTurretBuild it)) return;
            InputHandler.unitClear(it instanceof ControlBlock controlBlock ? controlBlock.unit().getPlayer() : null);
            float rotation = it.rotation;
            it.tile.setBlock(notAir, team);
            it = (BaseTurret.BaseTurretBuild) targetBuild;
            it.rotation = rotation;
            it.block.placeEffect.at(it, it.block.size);
        }

        @Override
        public void serialize(Writes write) {
            write.i(w(getTarget()));
            write.i(w(ammo));
            write.i(w(coolant));
            write.i(overdrive);
        }

        @Override
        public void deserialize(Reads read) {
            if (!getTarget(it -> it.id == read.i())) return;
            int id = read.i();
            ammo = getTarget(ItemTurret.class::isInstance) ? content.item(id) : content.liquid(id);
            coolant = content.liquid(read.i());
            overdrive = read.i();
            onConfig(ammo == null);
        }

        @Override
        public byte version() {
            return 1;
        }

        @Override
        public void write(Writes write) {
            write.bool(ammo instanceof Liquid);
            write.s(w(ammo));
            write.s(w(coolant));
            write.b(overdrive);
            TypeIO.writeVecNullable(write, commandPos);
        }

        @Override
        public void read(Reads read, byte revision) {
            if (revision == 0) {
                ammo = !read.bool()
                        ? content.item(read.s())
                        : content.liquid(read.s());
                coolant = content.liquid(read.s());
                overdrive = read.b();
            } else if (revision == 1) {
                ammo = !read.bool()
                        ? content.item(read.s())
                        : content.liquid(read.s());
                coolant = content.liquid(read.s());
                overdrive = read.b();
                commandPos = TypeIO.readVecNullable(read);
            }
        }
    }
}
