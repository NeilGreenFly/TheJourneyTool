package tjTool.dialogs;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.TextureRegion;
import arc.scene.ui.ScrollPane;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import mindustry.Vars;
import mindustry.ctype.Content;
import mindustry.gen.Icon;
import mindustry.gen.Tex;
import mindustry.mod.Mods.LoadedMod;
import mindustry.type.Category;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.BaseDialog;
import mindustry.world.Block;
import tjTool.world.Range;

import static mindustry.Vars.content;
import static mindustry.Vars.ui;
import static tjTool.widgets.TjTable.uiSize;
import static tjTool.world.LazyGetter.apply;
import static tjTool.world.LazyGetter.let;

public final class BlockListDialog extends BaseDialog {
    public LoadedMod mod;
    public Category cat;

    public BlockListDialog() {
        super("title");
        addCloseButton();
        cont.defaults().fillY();
        cont.table(Tex.paneLeft, root -> root.top().add(apply(new ScrollPane(new Table(pane ->
                Vars.mods.eachEnabled(loadedMod -> pane.button(button -> {
                    button.update(() -> button.setChecked(loadedMod == mod));
                    button.left().table(Tex.pane, icon -> icon.image(Tex.nomap).with(image ->
                            let(loadedMod.iconTexture, it -> image.setDrawable(new TextureRegion(it)))).size(50)).pad(5);
                    button.table(content -> {
                        content.defaults().left().pad(5);
                        content.add(loadedMod.meta.displayName).row();
                        content.add(loadedMod.meta.subtitle).color(Color.gray).row();
                    });
                }, Styles.clearNoneTogglei, () -> mod = mod != loadedMod ? loadedMod : null).growX().row()))), it -> {
            it.setScrollingDisabled(true, false);
            it.setOverscroll(false, false);
        })));
        cont.table(Tex.pane, root -> {
            root.top();
            Range.forEach(Category.all, (i, category) -> {
                let(root.button(ui.getIcon(category.name()), Styles.clearTogglei, () -> cat = cat != category ? category : null).size(uiSize).tooltip("@database-tag." + category.name()).get(), it -> it.update(() -> it.setChecked(category == cat)));
                if (i % 2 == 1) root.row();
            });
        });
        cont.table(root -> {
            root.top();
            root.button(Icon.copy, Styles.clearNonei, () -> {
                Seq<Block> all = Seq.with(content.getContentMap()).<Content>flatten().select(it -> it.minfo.mod == mod && it instanceof Block uc && !uc.isHidden() && uc.category == cat).as();
                if (!all.any()) return;
                int delta = all.max(it -> it.size).size + 2;
                int col = 8;
                int team = 1;
                StringBuilder builder = new StringBuilder();
                builder.append("set team ").append(team).append('\n');
                Range.forEach(all, (i, block) -> {
                    int offset = block.size / 2;
                    builder.append("op add x @thisx ").append(delta * (i / col) + block.size - 1 - offset).append('\n');
                    builder.append("op sub y @thisy ").append(delta * (i % col) + 2 + offset).append('\n');
                    builder.append("setblock block @").append(block.name).append(" x y team 0\n");
                });
                builder.append("stop\n");
                Core.app.setClipboardText(builder.toString());
            }).size(uiSize).disabled(ignore -> mod == null || cat == null);
        });
    }
}
