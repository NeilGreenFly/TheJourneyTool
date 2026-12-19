package tjTool.ui.widgets;

import arc.flabel.FLabel;
import arc.func.Boolp;
import arc.func.Cons;
import arc.graphics.Color;
import arc.math.Mathf;
import arc.scene.style.Drawable;
import arc.scene.ui.Button;
import arc.scene.ui.TextArea;
import arc.scene.ui.layout.Table;
import arc.util.Time;
import mindustry.gen.Icon;
import mindustry.gen.Tex;
import mindustry.graphics.Pal;
import mindustry.ui.Styles;
import tjTool.world.Range;

public final class FLabelDebugTable extends Table {
    public static String[] effects = new String[]{"ease", "jump", "shake", "sick", "wave", "wind", "rainbow", "gradient", "fade", "blink"};

    private boolean isClicked;
    private Button restart;
    private Boolp skip;
    private Boolp end;

    public FLabelDebugTable() {
        this(null);
    }

    public FLabelDebugTable(Drawable background) {
        super(background);
        float h = 40;
        var to = new FLabel("Click the button to refresh ->");
        var from = new TextArea("{rainbow}DEFAULT-TEXT{/rainbow} ");
        to.setWrap(true);

        defaults().growX();
        table(Styles.black6, title -> title.left().labelWrap("FLabel Debug").color(Color.darkGray)).margin(5).row();
        add(to).padTop(5).row();
        image().color(Color.darkGray).height(5).padTop(5).row();
        add(from).height(200).row();
        table(buttons -> {
            buttons.table(table -> {
                skip = table.button("skip", Styles.clearTogglet, null).with(setChecked(true)).size(h).get()::isChecked;
                end = table.button("/t", Styles.clearTogglet, null).with(setChecked(true)).tooltip("自动追加结束 /token").size(h).get()::isChecked;
                restart = table.button(Icon.upOpen, Styles.clearNonei, h, () -> {
                    to.restart(from.getText());
                    if (skip.get()) to.skipToTheEnd();
                    isClicked = true;
                }).with(it -> {
                    var color = it.getStyle().imageUpColor = Color.white.cpy();
                    it.update(() -> {
                        color.set(Color.white);
                        if (!isClicked) color.lerp(Pal.accent, Mathf.absin(Time.globalTime, 5, 1));
                        else it.update(null);
                    });
                }).height(h).growX().get();
                table.button(Icon.cancel, Styles.clearNonei, from::clearText).size(h);
            }).growX().row();
            buttons.add(new GridTable(2).by(table -> Range.forEach(effects, token -> table.button(token, Styles.cleart, () -> {
                from.setText(from.getText() + startToken(token) + (end.get() ? " T " + endToken(token) + " " : ""));
                restart.fireClick();
            }).margin(5).growX().tooltip(tooltip -> tooltip.background(Tex.paneLeft)
                    .add(new FLabel(startToken(token) + token + "-" + token)))))).growX().row();
        }).row();
    }

    public String startToken(String token) {
        return "{" + token + "}";
    }

    public String endToken(String token) {
        return "{/" + token + "}";
    }

    public <T extends Button> Cons<T> setChecked(boolean isChecked) {
        return it -> it.setChecked(isChecked);
    }
}
