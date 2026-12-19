package tjTool;

import tjTool.content.*;
import tjTool.ui.TjTexture;
import tjTool.ui.TjSettingTable;
import tjTool.ui.window.FloatingBall;
import tjTool.world.graphics.MultiModel;

public final class Register {

    public static void loadContent() {
        MultiModel.load();
        TjBlocks.load();
        TjOverride.load();
    }

    public static void init() {
        TjTexture.load();
        TjSettingTable.load();
        TjSettings.load();
        FloatingBall.load();
    }

}
