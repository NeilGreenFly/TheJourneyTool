package tjTool.world.blocks.sandbox;

import arc.func.Boolf;
import arc.util.Log;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.type.UnitType;
import mindustry.world.Block;
import mindustry.world.blocks.heat.HeatBlock;
import mindustry.world.blocks.payloads.BuildPayload;
import mindustry.world.blocks.payloads.Payload;
import mindustry.world.blocks.payloads.UnitPayload;
import mindustry.world.meta.BlockGroup;

import static mindustry.Vars.*;

public abstract class BaseSource extends SandboxBlock {
    protected static BuildPayload[] buildPayloadPool;
    protected static UnitPayload[] unitPayloadPool;

    public float powerProduction = 1000000f / 60f;
    public float heatOutput = 1000f;

    public BaseSource(String name) {
        super(name);
        hasPower = true;
        outputsPower = true;
        consumesPower = false;
        conductivePower = true;
        quickRotate = false;
        configurable = true;
        saveConfig = true;
        group = BlockGroup.transportation;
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

        protected void tryUpdateTile() {}

        protected void catchUpdateTile(Exception e) {
            enabled = false;
        }

        @Override
        public void updateTile() {
            try {
                tryUpdateTile();
            } catch (Exception e) { // NullPointerException
                catchUpdateTile(e);
                Log.err(e);
                deselect();
            }
        }

        @Override
        public float getPowerProduction() {
            return powerProduction;
        }

        @Override
        public float heat() {
            return heatOutput;
        }

        @Override
        public float heatFrac() {
            return 1;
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
    }
}
