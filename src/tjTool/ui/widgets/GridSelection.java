package tjTool.ui.widgets;

import arc.func.*;
import arc.graphics.Color;
import arc.math.Interp;
import arc.scene.actions.Actions;
import arc.scene.event.Touchable;
import arc.scene.ui.Image;
import arc.scene.ui.ScrollPane;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import mindustry.Vars;
import mindustry.ctype.UnlockableContent;
import mindustry.gen.Icon;
import mindustry.gen.Tex;
import mindustry.ui.Styles;
import mindustry.world.Block;
import mindustry.world.blocks.ItemSelection;
import tjTool.ui.TjBar;

import static tjTool.TjVars.*;
import static tjTool.world.LazyButton.*;
import static tjTool.world.LazyGetter.*;

/**
 * @author NeilGreenFly
 * @see ItemSelection#buildTable(Block, Table, Seq, Prov, Cons, boolean, int, int)
 */
public final class GridSelection {
    private static int counter;

    public static <T extends UnlockableContent> Table build(Seq<T> items, Prov<T> holder, Cons<T> changed) {
        return build(items, holder, changed, 5, 8);
    }

    public static <T extends UnlockableContent> Table build(Seq<T> items, Prov<T> holder, Cons<T> changed, int rows, int columns) {
        return new Table(Tex.paneLeft, table -> {
            table.margin(0, 10, 0, 0).top();
            Table content = new Table().left();
            table.add(TjBar.loadingBar()).color(Vars.player.team().color).height(5).growX().row();
            table.collapser(zoom -> {
                zoom.image(Icon.zoom).padLeft(5).padRight(5);
                apply(zoom.field(null, text -> {
                    content.clearChildren();
                    content.defaults().size(uiSize);
                    counter = 0;
                    items.each(it -> text.isEmpty() || it.localizedName.toLowerCase().contains(text.toLowerCase()), it -> {
                        add(content, it, text, holder, changed);
                        if (++counter % columns == 0) content.row();
                    });
                    content.pack();
                }).padBottom(4).left().growX().get(), it -> {
                    it.setMessageText("@players.search");
                    zoom.button(Icon.cancel, Styles.clearNonei, iconSize, () -> {
                        if (it.getText().isEmpty()) return;
                        it.clearText();
                        it.change();
                    }).size(uiSize).tooltip("@clear", true);
                    zoom.button(Icon.refreshSmall, Styles.clearNonei, it::change).size(uiSize).tooltip("@hosts.refresh", true);
                }).change();
            }, () -> (float) items.size / columns > rows * 1.5f).growX().row();
            table.add(apply(new ScrollPane(content, Styles.smallPane), it -> {
                it.setScrollingDisabled(true, false);
                it.setOverscroll(false, false);
                it.exited(() -> clearScrollFocus(it));
            })).pad(5).growX().maxHeight(uiSize * rows).row();
        });
    }

    private static <T extends UnlockableContent> void add(Table table, T item, String str, Prov<T> holder, Cons<T> changed) {
        (!str.isEmpty()
                ? table.add(lazyButton(item.uiIcon, () -> item == holder.get(), v -> changed.get(v ? item : null)))
                : table.stack(
                lazyButton(() -> item == holder.get(), v -> changed.get(v ? item : null)),
                new Table(t -> t.add(apply(new Image(item.uiIcon), it -> {
                    t.touchable = Touchable.disabled;
                    it.actions(
                            Actions.alpha(0),
                            Actions.scaleTo(1.3f, 1.3f),
                            Actions.delay(counter / 60f + 0.3f),
                            Actions.alpha(1, 0.3f, Interp.fastSlow),
                            Actions.scaleTo(1, 1, 0.4f, Interp.fastSlow));
                })).size(iconSize)),
                apply(new Image(), it -> {
                    it.touchable = Touchable.disabled;
                    it.color.set(Vars.player.team().color);
                    it.actions(
                            Actions.alpha(0),
                            Actions.delay(counter / 60f),
                            Actions.alpha(1, 0.2f, Interp.fastSlow),
                            Actions.alpha(0, 0.4f, Interp.fastSlow));
                }),
                apply(new Image(), it -> {
                    it.touchable = Touchable.disabled;
                    it.color.set(Color.black);
                    it.actions(
                            Actions.alpha(0.2f),
                            Actions.scaleTo(0.5f, 0.5f),
                            Actions.delay(counter / 60f),
                            Actions.parallel(
                                    Actions.alpha(0, 1, Interp.fastSlow),
                                    Actions.scaleTo(1, 1, 1, Interp.fastSlow)
                            ));
                })
        )).tooltip(item.localizedName, true);
    }

}
