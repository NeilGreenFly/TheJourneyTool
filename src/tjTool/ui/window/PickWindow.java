package tjTool.ui.window;

import arc.Core;
import arc.Graphics.Cursor.SystemCursor;
import arc.func.Cons;
import arc.func.Floatc;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.input.KeyCode;
import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.scene.Element;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.ui.Slider;
import arc.scene.ui.TextField;
import arc.scene.ui.layout.Table;
import arc.util.Align;
import arc.util.Tmp;
import mindustry.gen.Icon;
import mindustry.ui.Styles;
import tjTool.ui.TjStyles;
import tjTool.ui.TjTexture;
import tjTool.ui.widgets.DrawerElement;

import static tjTool.TjVars.uiSize;
import static tjTool.world.LazyGetter.apply;

public class PickWindow extends Window {
    protected static float step = 256;
    protected static float[] hsvTmp = new float[3];

    protected Color c = Color.white.cpy();
    protected Slider hSlider;
    protected Slider sSlider;
    protected Slider vSlider;
    protected TextField field;
    protected float h;
    protected float s = 1;
    protected float v = 1;

    public PickWindow() {
        super("Color Picker", null);
        resizable = false;
        colorChanged();
    }

    public static void gradient(float x, float y, float w, float h, float c1, float c2, int rot) {
        gradient(
                x - w / 2, y + h / 2,
                x - w / 2, y - h / 2,
                x + w / 2, y - h / 2,
                x + w / 2, y + h / 2,
                c1, c2, rot);
    }

    public static void gradient(float x1, float y1, float x2, float y2, float x3, float y3, float x4, float y4, float c1, float c2, int rot) {
        Fill.quad(
                x1, y1, Geometry.d8edge(rot).x == 1 ? c1 : c2,
                x2, y2, Geometry.d8edge(rot).y == 1 ? c1 : c2,
                x3, y3, Geometry.d8edge(rot).x == -1 ? c1 : c2,
                x4, y4, Geometry.d8edge(rot).y == -1 ? c1 : c2);
    }

    @Override
    protected void build() {
        float size = 40;
        content.defaults().pad(5);
        content.table(TjTexture.pxFrame, table -> table.add(new Element() {
            @Override
            public void draw() {
                super.draw();
                float stroke = 4;
                var color = Tmp.c1.a(1);

                gradient(getX(Align.center), getY(Align.center), width, height,
                        color.fromHsv(h, 1, 1).toFloatBits(), Color.whiteFloatBits, 2);
                gradient(getX(Align.center), getY(Align.center), width, height,
                        Color.blackFloatBits, Color.clearFloatBits, 1);

                gradient(getX(Align.center), y + height * v, width, stroke,
                        color.fromHsv(h, 0, v).inv().toFloatBits(),
                        color.fromHsv(h, 1, v).inv().toFloatBits(), 0);
                gradient(x + width * s, getY(Align.center), stroke, height,
                        Color.whiteFloatBits,
                        color.fromHsv(h, s, 1).inv().toFloatBits(), 1);

                Draw.color(color.fromHsv(h, s, v).inv());
                Fill.circle(x + width * s, y + height * v, stroke * 3);
                Draw.color(color.inv());
                Fill.circle(x + width * s, y + height * v, stroke * 2);

                Draw.reset();
            }
        }).with(it -> it.addListener(new InputListener() {
            private void change(float x, float y) {
                s = x / it.getWidth();
                v = y / it.getHeight();
                colorChanged();
            }

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button) {
                change(x, y);
                return true;
            }

            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                change(x, y);
            }

            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Element fromActor) {
                Core.graphics.cursor(SystemCursor.hand);
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Element toActor) {
                if (pointer == -1) Core.graphics.restoreCursor();
            }
        })).minSize(200).grow()).grow();
        content.stack(
                new Table(table -> table.add(DrawerElement.by(it ->
                        gradient(it.getX(Align.center), it.getY(Align.center), it.getWidth(), it.getHeight(),
                                Tmp.c1.a(1).fromHsv(h, s, 1).toFloatBits(),
                                Color.blackFloatBits, 3))).grow().pad(6)),
                vSlider = apply(new Slider(0, 1, 1 / step, true, TjStyles.pickerSliderV), colorChanged(f -> v = f))
        ).width(size).growY().row();
        content.defaults().height(size).growX();
        content.stack(
                new Table(table -> table.add(DrawerElement.by(it ->
                        gradient(it.getX(Align.center), it.getY(Align.center), it.getWidth(), it.getHeight(),
                                Tmp.c1.a(1).fromHsv(h, 1, v).toFloatBits(),
                                Tmp.c1.a(1).fromHsv(h, 0, v).toFloatBits(), 2))).grow().pad(6)),
                sSlider = apply(new Slider(0, 1, 1 / step, false, TjStyles.pickerSliderH), colorChanged(f -> s = f))
        ).row();
        content.stack(
                new Table(table -> table.image(TjTexture.hueDrawable).grow().pad(6)),
                hSlider = apply(new Slider(0, 360, 1, false, TjStyles.pickerSliderH), colorChanged(f -> h = f))
        ).row();
        content.table(table -> {
            table.stack(
                    new Table(t -> t.bottom().right().table(TjTexture.pxFrame, frame -> frame.image().with(it -> it.update(() -> it.color.set(c).inv())).grow()).size(40, uiSize)),
                    new Table(t -> t.top().left().table(TjTexture.pxFrame, frame -> frame.image().with(it -> it.update(() -> it.color.set(c))).grow()).size(40, uiSize))
            ).touchable(Touchable.enabled).with(it -> it.clicked(() -> {
                c.inv().toHsv(hsvTmp);
                h = hsvTmp[0];
                s = hsvTmp[1];
                v = hsvTmp[2];
                colorChanged();
            })).size(40 * 1.5f, 40 * 1.6f).padRight(10);
            table.image(Icon.grid);
            field = table.field("", fmt -> {
                if (fmt.length() < 6) return;
                try {
                    Color.valueOf(Tmp.c1, fmt).toHsv(hsvTmp);
                } catch (Exception e) {
                    return;
                }
                h = hsvTmp[0];
                s = hsvTmp[1];
                v = hsvTmp[2];
                colorChanged();
                field.setCursorPosition(fmt.length());
            }).width(150).get();
            field.setMaxLength(8);
            table.button(Icon.copy, Styles.clearNonei, () -> Core.app.setClipboardText(c.toString())).size(uiSize);
        }).height(-1).colspan(2);
    }

    private Cons<Slider> colorChanged(Floatc pre) {
        return it -> it.moved(f -> {
            pre.get(f);
            colorChanged();
        });
    }

    private void colorChanged() {
        h %= 360;
        s = Mathf.clamp(s);
        v = Mathf.clamp(v);
        c.fromHsv(h, s, v).a(1);
        hSlider.setValue(h);
        sSlider.setValue(s);
        vSlider.setValue(v);
        field.setText(c.toString());
    }




    /** 保留绘制方式 1 */
    @SuppressWarnings("unused")
    private static void drawSV1(float x, float y, float width, float height, float h, float parentAlpha) {
        var color = Tmp.c1.fromHsv(h, 1, 1).a(parentAlpha);
        Fill.quad(
                x + width, y + height, color.toFloatBits(),
                x + width, y, color.value(0).toFloatBits(),
                x, y, Color.blackFloatBits,
                x, y + height, Color.whiteFloatBits);
    }

    /** 保留绘制方式 2 */
    @SuppressWarnings("unused")
    private static void drawSV2(float x, float y, float width, float height, float h, float parentAlpha) {
        float[] bits = new float[5]; // final static
        float halfWidth = width / 2;
        float halfHeight = height / 2;
        float cx = x + halfWidth;
        float cy = y + halfHeight;
        var color = Tmp.c1.a(parentAlpha);
        bits[0] = color.fromHsv(h, 1, 1).toFloatBits();
        bits[1] = Color.whiteFloatBits; // color.fromHsv(h, 0, 1).toFloatBits();
        bits[2] = Color.blackFloatBits; // color.fromHsv(h, 0, 0).toFloatBits();
        bits[3] = color.fromHsv(h, 1, 0).toFloatBits();
        bits[4] = color.fromHsv(h, 0.5f, 0.5f).toFloatBits();
        for (int i = 0; i < 4; ++i) {
            var d1 = Geometry.d8edge(i);
            var d2 = Geometry.d8edge(i + 1);
            Fill.quad(cx, cy, bits[4], cx, cy, bits[4],
                    cx + d1.x * halfWidth,
                    cy + d1.y * halfHeight, bits[i],
                    cx + d2.x * halfWidth,
                    cy + d2.y * halfHeight, bits[(i + 1) % 4]);
        }
    }
}
