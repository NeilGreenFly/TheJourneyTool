package tjTool.ui.window;

import arc.Core;
import arc.Graphics.Cursor.SystemCursor;
import arc.func.Cons;
import arc.func.Floatc;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.TextureRegion;
import arc.input.KeyCode;
import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.scene.Element;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.ui.Slider;
import arc.scene.ui.TextField;
import arc.scene.ui.layout.Table;
import arc.util.Tmp;
import mindustry.gen.Icon;
import mindustry.ui.Styles;
import tjTool.ui.TjStyles;
import tjTool.ui.TjTexture;

import static arc.Core.graphics;
import static tjTool.TjVars.uiSize;
import static tjTool.world.LazyGetter.apply;

public class PickWindow extends Window {
    protected Color c;
    protected Slider sSlider;
    protected Slider vSlider;
    protected TextField field;
    protected float h;
    protected float s;
    protected float v;

    public PickWindow() {
        super("Color Picker", null);
        resizable = false;
        c = Color.white.cpy();
        s = 1;
        v = 1;
        colorChanged();
    }

    @Override
    protected void build() {
        float size = 40;
        var gradientRegion = new TextureRegion(TjTexture.gradientTexture(128));
        content.defaults().pad(5);
        content.table(TjTexture.pxFrame, table -> table.add(new Element() {
            @Override
            public void draw() {
                super.draw();
                var color = Tmp.c1.a(1);
                float r = 2;
                float stroke = r * 2;
                Draw.color(Color.white);
                Fill.crect(x, y, width, height);
                Draw.color(color.fromHsv(h, 1, 1));
                Draw.rect(gradientRegion, x + width / 2, y + height / 2, width, height, 180);
                Draw.color(Color.black);
                Draw.rect(gradientRegion, x + width / 2, y + height / 2, height, width, 90);

                Draw.color(color.fromHsv(h, 1, v).inv());
                Fill.crect(x, y + height * v - r, width, stroke);
                Draw.color(color.fromHsv(h, 0, v).inv());
                Draw.rect(gradientRegion, x + width / 2, y + height * v, width, stroke);

                Draw.color(color.fromHsv(h, s, 1).inv());
                Fill.crect(x + width * s - r, y, stroke, height);
                Draw.color(Color.white);
                Draw.rect(gradientRegion, x + width * s, y + height / 2, height, stroke, 90);

                Draw.color(color.fromHsv(h, s, v).inv());
                Fill.circle(x + width * s, y + height * v, stroke * 3);
                Draw.color(color.inv());
                Fill.circle(x + width * s, y + height * v, stroke * 2);

                Draw.color();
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
                graphics.cursor(SystemCursor.hand);
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Element toActor) {
                if (pointer == -1) graphics.restoreCursor();
            }
        })).minSize(200).grow()).growX();
        content.stack(
                new Table(table -> table.add(new Element() {
                    @Override
                    public void draw() {
                        super.draw();
                        Draw.color(Tmp.c1.fromHsv(h, s, 1).a(1));
                        Fill.crect(x, y, width, height);
                        Draw.color(Color.black);
                        Draw.rect(gradientRegion, x + width / 2, y + height / 2, height, width, 90);
                        Draw.color();
                    }
                }).grow().pad(6)),
                vSlider = apply(new Slider(0, 1, 1 / 128f, true, TjStyles.pickerSliderV), colorChanged(f -> v = f))
        ).width(size).growY().row();
        content.defaults().height(size).growX();
        content.stack(
                new Table(table -> table.add(new Element() {
                    @Override
                    public void draw() {
                        super.draw();
                        Draw.color(Tmp.c1.fromHsv(h, 1, v).a(1));
                        Fill.crect(x, y, width, height);
                        Draw.color(Tmp.c1.fromHsv(h, 0, v).a(1));
                        Draw.rect(gradientRegion, x + width / 2, y + height / 2, width, height);
                        Draw.color();
                    }
                }).grow().pad(6)),
                sSlider = apply(new Slider(0, 1, 1 / 128f, false, TjStyles.pickerSliderH), colorChanged(f -> s = f))
        ).row();
        content.stack(
                new Table(table -> table.image(TjTexture.hueDrawable).grow().pad(6)),
                apply(new Slider(0, 360, 1, false, TjStyles.pickerSliderH), colorChanged(f -> h = f))
        ).row();
        content.table(table -> {
            float[] hsv = new float[3];
            table.add("#");
            field = table.field("", fmt -> {
                if (fmt.length() < 6) return;
                try {
                    Color.valueOf(Tmp.c1, fmt).toHsv(hsv);
                } catch (Exception e) {
                    return;
                }
                h = hsv[0];
                s = hsv[1];
                v = hsv[2];
                colorChanged();
                field.setCursorPosition(fmt.length());
            }).get();
            field.setMaxLength(8);
            table.button(Icon.copy, Styles.clearNonei, () -> Core.app.setClipboardText(c.toString())).size(uiSize);
        }).colspan(2);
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
