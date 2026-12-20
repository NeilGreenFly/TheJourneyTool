package tjTool;

import mindustry.gen.Building;

import static arc.Core.input;
import static mindustry.Vars.*;

public final class TjVars {

    public static final int halfSize = tilesize / 2;
    public static final int circleSizes = 24;
    public static final float uiSize = 44f;
    public static final float iconSize = 32f;

    public static Building inputBuild() {
        return world.buildWorld(input.mouseWorld(control.input.getMouseX(), control.input.getMouseY()));
    }

}
