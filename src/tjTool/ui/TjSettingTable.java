package tjTool.ui;

import arc.func.Cons;
import arc.scene.style.Drawable;
import arc.struct.Seq;
import mindustry.gen.Icon;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.SettingsMenuDialog;
import mindustry.ui.dialogs.SettingsMenuDialog.*;
import tjTool.ui.dialogs.TjDialog;
import tjTool.ui.widgets.FLabelDebugTable;

import static arc.Core.settings;
import static mindustry.Vars.ui;
import static tjTool.TheJourney.theJourney;
import static tjTool.TjVars.*;
import static tjTool.world.Bundle.at;
import static tjTool.world.LazyGetter.apply;

/**
 * @see SettingsTable
 * @see SettingsMenuDialog#addCategory(String, Drawable, Cons)
 */
public final class TjSettingTable {

    public static final Setting autoShowLoad = new Setting("auto-show-load");
    public static final Setting alwaysShowFPS = new Setting("always-show-fps");
    public static final Setting buttonDrop = new Setting("button-drop");
    public static final Setting floatingBall = new Setting("floating-ball");
    public static final Setting cursorReferenceLines = new Setting("cursor-reference-lines");

    public static void load() {
        // 原本是可以直接调用 addCategory(...) 的, 但是我需要在后面追加一些不属于设置的部分,
        // 原本直接追加也是可以的因为 rebuild() 不再调用, 但是在 X 端这样是不行的, 我不得不重写 rebuild() 并手动调用一次, 原因不明.
        // 尽管这些也本不应该出现在设置中, 不过现阶段不做考虑.
        ui.settings.getCategories().add(apply(new SettingsCategory(at + theJourney.name + ".displayName", Icon.wrench, Setting::build) {{ builder.get(table = new SettingsTable() {
            @Override
            public void rebuild() {
                super.rebuild();
                row().table(table -> {
                    table.table(t -> {
                        t.left().defaults().size(uiSize);
                        t.button("TJ", Styles.cleart, TjDialog.updateDialog::show);
                        t.button(Icon.logic, Styles.clearNonei, TjDialog.blockListDialog::show);
                        t.button(Icon.settings, Styles.clearNonei, TjDialog.settingsViewerDialog::show);
                    }).padBottom(20).row();
                    table.add(new FLabelDebugTable()).growX().row();
                }).top().growX().padTop(50);
            }
        }); }}, v -> v.table.rebuild()));
    }

    public static class Setting {
        public static final Seq<Setting> booleanSettings = new Seq<>();

        private final String name;
        private final boolean def;
        private boolean staticValue;

        public Setting(String name) {
            this(name, false);
        }

        public Setting(String name, boolean def) {
            this.name = name;
            this.def = def;
            booleanSettings.add(this);
        }

        public String key() {
            return theJourney.name + "-" + name;
        }

        public boolean getBool() {
            return staticValue;
        }

        public static void build(SettingsTable table) {
            booleanSettings.each(v -> {
                table.checkPref(v.key(), v.def, b -> v.staticValue = b);
                v.staticValue = settings.getBool(v.key());
            });
        }
    }

}
