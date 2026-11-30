package tjTool.dialogs;

import arc.flabel.FLabel;
import arc.scene.ui.ImageButton;
import arc.scene.ui.ScrollPane;
import arc.scene.ui.layout.Table;
import mindustry.gen.Icon;
import mindustry.graphics.Pal;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.BaseDialog;
import tjTool.core.TjBundle;
import tjTool.world.Range;

import static tjTool.TheJourney.theJourney;
import static tjTool.widgets.TjTable.*;
import static tjTool.world.LazyGetter.*;

public class UpdateDialog extends BaseDialog {
    private final Table frame = new Table().top().left();

    /**
     * 其实我不太清楚怎么解析比较好, 目前尚且如此吧
     */
    private void init() {
        String open = "<open>";
        Range.forEach(theJourney.root.child("log").child("update.txt").readString().split("(?m)^## "), it -> {
            if (it.isBlank()) return;
            int ln = it.indexOf('\n');
            if (ln < 0) return;
            String title = it.substring(0, ln).trim();
            String content = it.substring(ln + 1).trim();
            if (content.startsWith(open)) entry(title, content.substring(open.length()).trim(), true);
            else entry(title, content, false);
        });
    }

    public UpdateDialog() {
        super(TjBundle.getThis("saying"));
        addCloseButton();
        cont.table(table -> {
            // table.button("=", SettingsViewerDialog::show).row();
            table.button("-", DebugDialog::show).row();
        }).top().get().color.a(0.2f); // debug
        init();
        cont.table(table -> {
            titleRow(table, "更新日志");
            table.add(apply(new ScrollPane(frame, Styles.smallPane), panel -> {
                panel.setScrollingDisabled(true, false);
                panel.setOverscroll(false, false);
                panel.exited(() -> clearScrollFocus(panel));
            })).grow().row();
            titleRow(table, "彩蛋");
            // Note 外边必须套一层 Table, 否则在展开 Collapser 超出屏幕导致 ScrollPane 启用滑块后, FLabel 会变回白色, 原因不明.
            // Note 好我找到原因了, 是 .growX() 导致的, 这里不可以使用 grow 方法.
            table.add(new FLabel("""
                {rainbow=2;;0.25}\
                其实这一页都是彩蛋喵
                以及这一页是硬编码的
                所以使用其他语言也只能看到中文
                关注 Neil 谢谢喵\
                {/rainbow}""")).left().pad(8).row();
        }).growY().width(600);
    }

    private void titleRow(Table table, String title) {
        table.add(title).color(Pal.accent).growX().left().row();
        table.image().color(Pal.accent).height(4).growX().padTop(5).padBottom(5).row();
    }

    private void entry(String title, String content, boolean open) {
        var button = apply(new ImageButton(Icon.none, Styles.emptyi), it -> {
            it.setChecked(open);
            let(it.getStyle(), style -> {
                style.imageUpColor = Pal.gray;
                style.imageUp = Icon.upOpen;
                style.imageChecked = Icon.downOpen;
            });
        });
        frame.table(top -> {
            top.add(title).color(Pal.gray);
            top.image().color(Pal.gray).height(4).growX().pad(5);
            top.add(button).size(iconSize).padRight(10).row();
        }).growX().row();
        frame.collapser(it -> it.left().labelWrap("[lightgray]" + content).growX().padBottom(10),
                button::isChecked).growX().pad(4, 20, 0, 20).row();
    }
}
