package tjTool.ui.window;

import arc.Core;
import arc.Graphics.Cursor.SystemCursor;
import arc.func.Boolp;
import arc.func.Cons;
import arc.graphics.Color;
import arc.input.KeyCode;
import arc.math.Mathf;
import arc.scene.Element;
import arc.scene.event.EventListener;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.style.Drawable;
import arc.scene.ui.ImageButton;
import arc.scene.ui.layout.Cell;
import arc.scene.ui.layout.Collapser;
import arc.scene.ui.layout.Table;
import arc.util.Align;
import arc.util.Nullable;
import mindustry.Vars;
import mindustry.gen.Icon;
import mindustry.gen.Iconc;
import mindustry.gen.Tex;
import mindustry.ui.Styles;
import tjTool.event.DragListener;
import tjTool.ui.widgets.GridTable;

import static arc.Core.graphics;
import static arc.Graphics.Cursor;
import static mindustry.Vars.state;
import static tjTool.TjVars.uiSize;
import static tjTool.event.DragListener.checkPosition;
import static tjTool.ui.window.FloatingBall.topGroup;
import static tjTool.world.LazyGetter.*;

public class Window extends Table {
    public static final int V = Align.top | Align.bottom;
    public static final int H = Align.left | Align.right;

    public static final float minWidth = 200;
    public static final float minHeight = 100;

    public static final Boolp destroyWhenIsNotGame = () -> !state.isGame();

    protected boolean resizable = true;

    protected Cell<?> cell;
    protected Boolp isNotCollapsed;
    protected Table topRoot;
    protected Table topTable;
    protected Table content = new Table().margin(10).top().left();

    protected @Nullable Runnable destroyed;

    public static Window window(String title, Cons<Table> content) {
        return new Window(title, content);
    }

    public static Window window(Cons<Table> buildTop, Cons<Table> content) {
        return new Window(buildTop, content);
    }

    protected Window(String title, Cons<Table> content) {
        this(top -> top.add(Iconc.rightOpen + " " + title).color(Color.gray).pad(10), content);
    }

    protected Window(Cons<Table> buildTop, Cons<Table> content) {
        topGroup.addChild(this);
        touchable = Touchable.enabled;
        update(() -> {});
        clicked(this::toFront);

        stack(
                new Table(Tex.paneLeft, table -> {
                    table.margin(0, 10, 0, 0).top().left();
                    var collapser = new Collapser(t -> cell = t.pane(this.content).with(it -> {
                        it.setOverscroll(false, false);
                        it.exited(() -> clearScrollFocus(it));
                    }).size(minWidth, minHeight).grow(), false) {
                        @Override
                        public float getPrefWidth() {
                            return isCollapsed() ? minWidth : super.getPrefWidth();
                        }
                    };
                    table.table(Tex.whiteui, top -> {
                        topRoot = top;
                        top.touchable = Touchable.enabled;
                        top.addListener(new DragListener(this, top));
                        top.table(buildTop).with(it -> topTable = it).expand().left();
                        top.add(new ImageButton(Icon.none, Styles.clearNoneTogglei)).size(uiSize).with(it -> {
                            apply(it.getStyle(), style -> {
                                style.checked = Styles.none;
                                style.imageUp = Icon.upOpen;
                                style.imageChecked = Icon.downOpen;
                            });
                            isNotCollapsed = it::isChecked;
                            it.changed(() -> collapser.setCollapsed(!it.isChecked(), false));
                        }).get().fireClick();
                        top.button(Icon.cancel, Styles.clearNonei, this::destroy).size(uiSize);
                    }).color(Color.darkGray).height(uiSize).growX().row();
                    table.add(collapser).growX().row();
                }),

                new GridTable(3).by(resize -> {
                    resize.touchable(() -> resizable && isNotCollapsed.get() ? Touchable.childrenOnly : Touchable.disabled);
                    float pad = 5f;
                    Color padColor = Color.clear; // Color.cyan.cpy().a(0.2f);

                    // TODO Use Table instead of Image, then add an arrow into it...
                    resize.image().color(padColor).size(pad).with(it -> it.addListener(resizeListener(it, Align.topLeft)));
                    resize.image().color(padColor).height(pad).growX().with(it -> it.addListener(resizeListener(it, Align.top)));
                    resize.image().color(padColor).size(pad).with(it -> it.addListener(resizeListener(it, Align.topRight)));

                    resize.image().color(padColor).width(pad).growY().with(it -> it.addListener(resizeListener(it, Align.left)));
                    resize.image((Drawable) null).grow().with(it -> it.addListener(new DragListener(this, it))).touchable(Touchable.disabled); // TODO 我想我暂时不需要这个, 但是如果有自然更好...
                    resize.image().color(padColor).width(pad).growY().with(it -> it.addListener(resizeListener(it, Align.right)));

                    resize.image().color(padColor).size(pad).with(it -> it.addListener(resizeListener(it, Align.bottomLeft)));
                    resize.image().color(padColor).height(pad).growX().with(it -> it.addListener(resizeListener(it, Align.bottom)));
                    resize.image().color(padColor).size(pad).with(it -> it.addListener(resizeListener(it, Align.bottomRight)));
                })
        ).grow();
        if (content != null) content.get(this.content);
        build();
        resize();
        cell.getTable().invalidateHierarchy();
    }

    protected void build() {}

    public void destroy() {
        let(parent, it -> it.removeChild(this));
        let(destroyed, Runnable::run);
    }

    public Window destroyed(Runnable destroyed) {
        this.destroyed = destroyed;
        return this;
    }

    @SuppressWarnings("unchecked")
    public <T extends Window> T applyWith(Cons<T> with) {
        T window = (T) this;
        with.get(window);
        return window;
    }

    @Override
    public Window update(Runnable r) {
        return (Window) super.update(() -> {
            float x = getX(Align.left);
            float y = getY(Align.top);
            pack();
            setPosition(x, y, Align.topLeft);
            checkPosition(this);
            r.run();
        });
    }

    public void resize() {
        cell.minSize(minWidth, minHeight).maxSize(-1);
    }

    public static int flip(int alignment) {
        if ((alignment & V) != 0) alignment ^= V;
        if ((alignment & H) != 0) alignment ^= H;
        return alignment;
    }

    protected void resize(int alignment, float width, float height) {
        alignment = flip(alignment);
        float x = getX(alignment);
        float y = getY(alignment);
        cell.size(Mathf.clamp(width, Math.max(minWidth, topRoot.getMinWidth()), graphics.getWidth()),
                Mathf.clamp(height, minHeight, graphics.getHeight())
        ).getTable().invalidateHierarchy();
        pack();
        setPosition(x, y, alignment);
    }

    protected EventListener resizeListener(Element frag, int alignment) {
        Cursor cursor = (alignment & H) != 0 && (alignment & V) != 0 ? Vars.ui.repairCursor
                : (alignment & H) != 0 ? SystemCursor.horizontalResize : SystemCursor.verticalResize;

        return new InputListener() {
            private boolean isDragging;

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button) {
                toFront();
                isDragging = false;
                return true;
            }

            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                if (!isDragging) {
                    isDragging = true;
                    Core.scene.cancelTouchFocusExcept(this, frag);
                }
                resize(alignment,
                        cell.get().getWidth() + ((alignment & H) != 0 ? (Mathf.clamp(event.stageX, 0, graphics.getWidth()) - getX(alignment)) * Mathf.sign(Align.isRight(alignment)) : 0),
                        cell.get().getHeight() + ((alignment & V) != 0 ? (Mathf.clamp(event.stageY, 0, graphics.getHeight()) - getY(alignment)) * Mathf.sign(Align.isTop(alignment)) : 0));
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, KeyCode button) {
                isDragging = false;
            }

            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Element fromActor) {
                graphics.cursor(cursor);
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Element toActor) {
                if (pointer == -1) graphics.restoreCursor();
            }
        };
    }
}
