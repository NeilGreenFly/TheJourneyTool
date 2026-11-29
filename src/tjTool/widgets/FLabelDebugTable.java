package tjTool.widgets;

import arc.flabel.FLabel;
import arc.graphics.Color;
import arc.scene.style.Drawable;
import arc.scene.ui.TextArea;
import arc.scene.ui.layout.Table;
import mindustry.gen.Icon;
import mindustry.gen.Tex;
import mindustry.ui.Styles;
import tjTool.world.Range;

import static tjTool.world.LazyGetter.apply;

public final class FLabelDebugTable extends Table {
    public static String[] effects = new String[]{"ease", "jump", "shake", "sick", "wave", "wind", "rainbow", "gradient", "fade", "blink"};

    public FLabelDebugTable() {
        this(null);
    }

    public FLabelDebugTable(Drawable background) {
        super(background);
        float h = 40;
        var to = new FLabel("Click the button to refresh ->");
        var from = new TextArea("{rainbow}DEFAULT-TEXT{/rainbow} ");
        to.setWrap(true);

        table(Styles.black6, title -> title.left().labelWrap("FLabel Debug").color(Color.darkGray)).margin(5).growX().row();
        add(to).growX().padTop(5).row();
        image().color(Color.darkGray).height(5).growX().padTop(5).row();
        add(from).height(200).growX().row();
        table(buttons -> {
            var skip = apply(buttons.button("skip", Styles.clearTogglet, null).size(h).get(), v -> v.setChecked(true));
            var restart = buttons.button(Icon.upOpen, Styles.clearNonei, h, () -> {
                to.restart(from.getText());
                if (skip.isChecked()) to.skipToTheEnd();
            }).growX().get();
            var end = apply(buttons.button("/t", Styles.clearTogglet, null).tooltip("自动追加结束 /token").size(h).get(), v -> v.setChecked(true));
            buttons.row().table(q -> Range.forEach(effects, (i, token) -> {
                q.button(token, Styles.cleart, () -> {
                    from.setText(from.getText() + startToken(token) + (end.isChecked() ? " T " + endToken(token) + " " : ""));
                    restart.fireClick();
                }).margin(5).growX().tooltip(tooltip -> tooltip.background(Tex.paneLeft)
                        .add(new FLabel(startToken(token) + token + "-" + token)));
                if (i % 2 == 1) q.row();
            })).colspan(2).growX().row();
        }).growX().row();
    }

    public String startToken(String token) {
        return "{" + token + "}";
    }

    public String endToken(String token) {
        return "{/" + token + "}";
    }
}
