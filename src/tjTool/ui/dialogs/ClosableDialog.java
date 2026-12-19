package tjTool.ui.dialogs;

import arc.Core;
import mindustry.gen.Icon;
import mindustry.ui.dialogs.BaseDialog;

public class ClosableDialog extends BaseDialog {
    public ClosableDialog(String title) {
        super(title);
        addCloseButton();
    }

    public ClosableDialog(String title, DialogStyle style) {
        super(title, style);
        addCloseButton();
    }

    public void addExitButton() {
        addExitButton(210f);
    }

    public void addExitButton(float width) {
        buttons.button("@quit", Icon.exit, Core.app::exit).size(width, 64f);
    }
}
