package tjTool.widgets;

import arc.scene.event.Touchable;
import arc.scene.ui.layout.WidgetGroup;
import tjTool.dialogs.TjSettingTable;

public class TopGroup extends WidgetGroup {
    public TopGroup() {
        name = "TJ";
        touchable = Touchable.childrenOnly;
        visibility = TjSettingTable.floatingBall::getBool;
        setFillParent(true);
        update(() -> {
            if (visible) toFront();
        });
    }
}
