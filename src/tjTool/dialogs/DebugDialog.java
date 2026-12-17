package tjTool.dialogs;

import mindustry.content.TechTree;
import mindustry.ctype.UnlockableContent;
import mindustry.gen.Icon;
import tjTool.widgets.TjDrawable;

import static arc.Core.settings;
import static mindustry.Vars.*;

public final class DebugDialog extends ClosableDialog {

    public static Runnable clearResearch = () -> ui.showConfirm(
            "@confirm", "@settings.clearresearch.confirm", () -> {
                universe.clearLoadoutInfo();
                TechTree.all.each(TechTree.TechNode::reset);
                content.each(c -> {
                    if (c instanceof UnlockableContent u) u.clearUnlock();
                });
                settings.remove("unlocks");
            });

    public DebugDialog() {
        super("Debug");
        addExitButton();
        cont.table(TjDrawable.frame, table -> {
            table.defaults().width(200);
            table.button("@database", Icon.book, ui.database::show).row();
            table.button("@research", Icon.tree, ui.research::show).row();
            table.button("@settings.clearresearch", Icon.trash, clearResearch).row();
            table.button("unlock", Icon.zoom, () -> content.each(c -> {
                if (c instanceof UnlockableContent u) u.unlock();
            })).row();
        }).margin(66).row();
    }
}
