package tjTool.world.consumers;

import arc.scene.ui.layout.Table;
import mindustry.gen.Building;
import mindustry.type.ItemStack;
import mindustry.type.LiquidStack;
import mindustry.ui.ReqImage;

import static mindustry.world.meta.StatValues.stack;
import static tjTool.widgets.TjTable.iconSize;
import static tjTool.world.Range.*;

public class SingleConsumer extends BaseConsumer {
    public float craftTime = 60;
    public MultiStack output;
    public float usage;
    public float heatRequirement;
    // TODO liquidOutputDirections

    private SingleConsumer(MultiStack input, MultiStack output) {
        this.input = input;
        this.output = output;
    }

    @Override
    public void init() {
        super.init();
        output.init();
    }

    @Override
    public boolean hasItems() {
        return super.hasItems() || outputsItems();
    }

    @Override
    public boolean hasLiquids() {
        return super.hasLiquids() || outputsLiquid();
    }

    public boolean outputsItems() {
        return output.hasItems();
    }

    public boolean outputsLiquid() {
        return output.hasLiquids();
    }

    public static SingleConsumer by(float sec) {
        return byTick(sec * 60f);
    }

    public static SingleConsumer byTick(float craftTime) {
        var singleConsumer = new SingleConsumer(new MultiStack(), new MultiStack());
        singleConsumer.craftTime = craftTime;
        return singleConsumer;
    }

    public SingleConsumer inputBy(ItemStack[] items, LiquidStack[] liquids) {
        input = new MultiStack(items, liquids);
        return this;
    }

    public SingleConsumer outputBy(ItemStack[] items, LiquidStack[] liquids) {
        output = new MultiStack(items, liquids);
        return this;
    }

    public SingleConsumer powerPerSec(int usage) {
        return power(usage / 60f);
    }

    public SingleConsumer power(float usage) {
        this.usage = usage;
        return this;
    }

    public SingleConsumer heat(float heat) {
        this.heatRequirement = heat;
        return this;
    }

    public boolean consPower() {
        return usage > 0;
    }

    public boolean consHeat() {
        return heatRequirement > 0;
    }

    public void displayConsumption(Table table, Building building) {
        table.table(c -> {
            c.defaults().size(iconSize).padRight(8);
            forEach(input.items, it -> c.add(new ReqImage(stack(it), () -> building.items.has(it.item, it.amount))));
            forEach(input.liquids, it -> c.add(new ReqImage(it.liquid.uiIcon, () -> building.liquids.get(it.liquid) > 0)));
        });
    }
}
