package tjTool.world.blocks.sandbox;

import arc.func.Boolf;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Log;
import arc.util.Nullable;
import mindustry.content.Fx;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.graphics.Pal;
import mindustry.type.UnitType;
import mindustry.world.Block;
import mindustry.world.blocks.heat.HeatBlock;
import mindustry.world.blocks.payloads.BuildPayload;
import mindustry.world.blocks.payloads.Payload;
import mindustry.world.blocks.payloads.UnitPayload;
import mindustry.world.meta.BlockGroup;

import static mindustry.Vars.*;
import static tjTool.core.TjVars.halfSize;

public abstract class BaseSource extends SandboxBlock {
    protected static BuildPayload[] buildPayloadPool;
    protected static UnitPayload[] unitPayloadPool;

    public float powerProduction = outputCount / 60f;
    public float heatOutput = 1000f;

    public BaseSource(String name) {
        super(name);
        hasPower = true;
        outputsPower = true;
        consumesPower = false;
        conductivePower = true;
        quickRotate = false;
        group = BlockGroup.transportation;
    }

    @Override
    protected void beforeConfig() {
        super.beforeConfig();
        configurable = true;
        saveConfig = true;
        commandable = true;
    }

    @Override
    protected void config() {
        super.config();
        config(Block.class, (BuildType build, Block v) -> {
            lastConfig = null;
            if (v.isAir()) build.configAir();
            else build.configNotAir(v);
        });
    }

    @Override
    public void load() {
        super.load();
        buildPayloadPool = new BuildPayload[content.blocks().size];
        unitPayloadPool = new UnitPayload[content.units().size];
    }

    protected static void payloadPool(Block block, Team team, Boolf<BuildPayload> run) {
        if (buildPayloadPool[block.id] == null) buildPayloadPool[block.id] = new BuildPayload(block, team);
        else buildPayloadPool[block.id].build.team(team);
        if (run.get(buildPayloadPool[block.id])) buildPayloadPool[block.id] = null;
    }

    protected static void payloadPool(UnitType unit, Team team, Boolf<UnitPayload> run) {
        if (unitPayloadPool[unit.id] == null) unitPayloadPool[unit.id] = new UnitPayload(unit.create(team));
        else unitPayloadPool[unit.id].unit.team(team);
        if (run.get(unitPayloadPool[unit.id])) unitPayloadPool[unit.id] = null;
    }

    protected static boolean canProduce(Block block) {
        return block.isVisible() && !state.rules.isBanned(block) && block.environmentBuildable();
    }

    protected static boolean canProduce(UnitType unit) {
        return !unit.isHidden() && !unit.isBanned() && unit.supportsEnv(state.rules.env);
    }

    protected static <T extends Payload> Boolf<T> dumpPayload(Building self, Building dumpTo) {
        return payload -> {
            boolean accept = dumpTo.acceptPayload(self, payload);
            if (accept) dumpTo.handlePayload(self, payload);
            return accept;
        };
    }

    public abstract class BuildType extends SandboxBlock.BuildType implements HeatBlock {
        public @Nullable Vec2 commandPos;
        public boolean error;

        protected void tryUpdateTile() {}

        protected void catchUpdateTile(Exception e) {
            enabled = false;
            error = true;
        }

        @Override
        public void updateTile() {
            if (!error) {
                try {
                    tryUpdateTile();
                } catch (Exception e) { // NullPointerException
                    Log.err(e);
                    catchUpdateTile(e);
                    deselect();
                }
            } else if (Mathf.chanceDelta(0.03)) Fx.regenSuppressParticle.at(
                    x + Mathf.range(block.size * halfSize - 1f),
                    y + Mathf.range(block.size * halfSize - 1f), Pal.remove);
        }

        @Override
        public float getPowerProduction() {
            return enabled ? powerProduction : 0;
        }

        @Override
        public float heat() {
            return enabled ? heatOutput : 0;
        }

        @Override
        public float heatFrac() {
            return 1;
        }

        @Override
        public void onCommand(Vec2 target) {
            commandPos = target;
        }

        @Override
        public Vec2 getCommandPosition() {
            return commandPos;
        }

        public boolean configureBy(Building building, boolean b) {
            return building.block == block;
        }

        public void configAll(Runnable pre) {
            configAll(pre, false);
        }

        public void configAll(Runnable pre, boolean b) {
            pre.run();
            configAll(config(), b);
        }

        public void configAll(Object value) {
            configAll(value, false);
        }

        public void configAll(Object value, boolean b) {
            var seq = control.input.commandBuildings;
            if (!seq.contains(it -> configureBy(it, b))) configure(value);
            else seq.each(it -> configureBy(it, b), it -> it.configure(value));
        }

        public void configAir() {
            commandPos = null;
        }

        public void configNotAir(Block notAir) {}
    }
}
