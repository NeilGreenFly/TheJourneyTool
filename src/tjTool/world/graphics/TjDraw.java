package tjTool.world.graphics;

import arc.func.Boolf3;
import arc.graphics.Color;
import arc.graphics.g2d.*;
import arc.math.Mathf;
import arc.scene.ui.layout.Scl;
import arc.util.Align;
import arc.util.Time;
import arc.util.pooling.Pools;
import mindustry.gen.Building;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.ui.Fonts;
import mindustry.world.Block;

import static arc.Core.camera;
import static arc.math.geom.Geometry.*;
import static mindustry.Vars.renderer;
import static mindustry.Vars.tilesize;
import static tjTool.core.TjVars.halfSize;
import static tjTool.world.LazyGetter.*;
import static tjTool.world.Range.*;

@SuppressWarnings("unused")
public final class TjDraw {

    private static final Color c1 = new Color();
    private static final Color c2 = new Color();

    public static float z = 2f;
    public static final Color rainbow = new Color();

    public static void update() {
        rainbow.set(rainbow(25f, 100f));
    }

    public static Color rainbow(float s, float v) {
        return Color.HSVtoRGB(Time.globalTime % 360, s, v, c1.a(1));
    }

    /**
     * @param rawtext Rawtext
     * @param color Readonly
     * @param colorTo Readonly
     * @return Gradient text
     * @author NeilGreenFly
     */
    public static String gradient(String rawtext, Color color, Color colorTo) {
        int length = rawtext.length();
        return apply(new StringBuilder(length * 14), builder -> forRange(length, i -> let(rawtext.charAt(i), it -> {
            if (it == ' ') builder.append(it);
            else builder.append(cFmt(c1.set(color).lerp(colorTo, (float) i / length))).append(it).append("[]");
        }))).toString();
    }

    public static void arcCircle(float x, float y, float radius, int sectors, float fraction, float rotateSpeed) {
        for (int i = 0; i < sectors; i += 1)
            Lines.arc(x, y, radius, fraction, i * 360f / sectors - Time.time * rotateSpeed);
    }

    public static void lightPoly(Building building) {
        lightPoly(building, 4, building.team.color);
    }

    public static void lightPoly(Building building, Color color) {
        lightPoly(building, 4, color);
    }

    public static void lightPoly(Building building, int sides, Color color) {
        lightPoly(building.x, building.y, sides, building.block.size * tilesize, color);
    }

    public static void lightPoly(float x, float y, int sides, float radius, Color color) {
        lightPoly(x, y, sides, radius, color, 0);
    }

    public static void lightPoly(float x, float y, int sides, float radius, Color color, float angle) {
        Fill.lightInner(x, y, sides, Math.max(0, radius * 0.6f), radius, angle,
                c1.set(color).a(0),
                c2.set(color).a(0.7f));
        Draw.color(color);
        Lines.stroke(1);
        Lines.poly(x, y, sides, radius + 0.5f, angle);
        Draw.reset();
    }

    public static void overdrive(Building building, Color color, float heat) {
        overdrive(building, color, color, heat);
    }

    public static void overdrive(Building building, Color from, Color to, float heat) {
        float f = 1f - (Time.time / 100f) % 1f;
        float r = Math.max(0, Mathf.clamp(2f - f * 2f) * building.block.size * halfSize - f - 0.2f);
        float w = Mathf.clamp(0.5f - f) * building.block.size * tilesize;
        Draw.color(to, from, f);
        Lines.stroke((2f * f + 0.1f) * heat);
        Lines.beginLine();
        for (int i = 0; i < 4; ++i) {
            Lines.linePoint(
                    building.x + d4(i).x * r + d4(i).y * w,
                    building.y + d4(i).y * r - d4(i).x * w);
            if (f < 0.5f) Lines.linePoint(
                    building.x + d4(i).x * r - d4(i).y * w,
                    building.y + d4(i).y * r + d4(i).x * w);
        }
        Lines.endLine(true);
        Draw.reset();
    }

    /**
     * Draw reference lines when placing.
     * @see TjDraw#drawPlace(Block, int, int, float, boolean)
     */
    public static void drawPlace(Block block, int x, int y, boolean valid) {
        drawPlace(block, x, y, 16, valid);
    }

    /**
     * Draw reference lines when placing.
     * For example:
     * <blockquote><pre>
     *     {@code @Override}
     *     public void drawPlace(int x, int y, int rotation, boolean valid) {
     *         super.drawPlace(x, y, rotation, valid);
     *         TjDraw.drawPlace(this, x, y, valid);
     *     }
     * </pre></blockquote>
     * @param block  The block which is placing
     * @param x      x
     * @param y      y
     * @param length Unit: block
     * @param valid  Whether it is allowed to place this block here
     * @author NeilGreenFly
     * @see mindustry.world.Block#drawPlace(int, int, int, boolean)
     */
    public static void drawPlace(Block block, int x, int y, float length, boolean valid) {
        float width = 2;
        float r = halfSize * block.size;
        float l = tilesize * length;
        float[] w = new float[]{width / 2f, r - width};
        float cx = tilesize * x + block.offset;
        float cy = tilesize * y + block.offset;
        Color color = c1.set(valid ? rainbow : Pal.remove);
        float[] c = new float[]{
                color.a(0.5f).toFloatBits(),
                color.a(0.25f).toFloatBits(),
                color.a(0).toFloatBits()};
        Draw.color(color.a(0.35f));
        for (int i = 0; i < 4; i += 1) {
            for (int j = 0; j < 3; j += 1) {
                float ccx = cx + r * d4(i).x + d4(i).y * (r - width / 2f) * d4(i + j - 1).x;
                float ccy = cy + r * d4(i).y + d4(i).x * (r - width / 2f) * d4(i + j - 1).y;
                float dx = d4(i).y * w[j % 2];
                float dy = d4(i).x * w[j % 2];
                Fill.quad(
                        ccx + dx,
                        ccy + dy, c[j % 2],
                        ccx - dx,
                        ccy - dy, c[j % 2],
                        ccx - dx + d4(i).x * l,
                        ccy - dy + d4(i).y * l, c[2],
                        ccx + dx + d4(i).x * l,
                        ccy + dy + d4(i).y * l, c[2]);
            }
            Fill.rect(
                    cx + (r + w[0]) * d4(i).x,
                    cy + (r + w[0]) * d4(i).y,
                    w[i % 2] * 2,
                    w[(i + 1) % 2] * 2);
        }
        Draw.color();
    }

    public static void drawPlace(Block block, int x, int y) {
        float[] r = new float[]{block.size * halfSize, tilesize * 16};
        float cx = x * tilesize + block.offset;
        float cy = y * tilesize + block.offset;
        Color color = rainbow;
        float from = color.a(0.25f).toFloatBits();
        float to = color.a(0).toFloatBits();
        for (int i = 0; i < 4; ++i) Fill.quad(
                cx + r[0] * d8edge(i).x, cy + r[0] * d8edge(i).y, from,
                cx + r[0] * d8edge(i - 1).x, cy + r[0] * d8edge(i - 1).y, from,
                cx + r[(i + 1) % 2] * d8edge(i - 1).x, cy + r[i % 2] * d8edge(i - 1).y, to,
                cx + r[(i + 1) % 2] * d8edge(i).x, cy + r[i % 2] * d8edge(i).y, to);
    }

    public static void drawSelected(Building building) {
        drawSelected(building.x, building.y, building.block.size * halfSize);
    }

    public static void drawSelected(float x, float y, float r) {
        r -= halfSize;
        for (int i = 0; i < 4; i += 1) Draw.rect("block-select",
                x - r * d8edge[i].x,
                y - r * d8edge[i].y,
                i * 90);
    }

    /**
     * 设置信标高度 ( >= 1 )
     * @see TjDraw#beacon(float, float, float, Color, float, Boolf3, TextureRegion)
     */
    public static void beacon(float height) {
        z = height;
    }

    /**
     * Draw a beacon.
     * @see TjDraw#beacon(float, float, float, Color, float, Boolf3, TextureRegion)
     */
    public static void beacon(Building building, Color color, TextureRegion icon) {
        Boolf3<Float, Float, Integer> b = (x, y, i) -> {
            // Building building = world.buildWorld(x, y);
            Building other = null;
            if (building != null) other = building.nearby(d4x[i] * (building.block.size / 2 + 1), d4y[i] * (building.block.size / 2 + 1));
            return (building == null || other == null || !(building.block == other.block &&
                    building.x + building.block.size * tilesize * d4x[i] == other.x &&
                    building.y + building.block.size * tilesize * d4y[i] == other.y));
        };
        beacon(building.x, building.y, building.block.size * halfSize, color, 0.7f, b, icon);
    }

    /**
     * Draw a beacon.
     * @see TjDraw#beacon(float, float, float, Color, float, Boolf3, TextureRegion)
     */
    public static void beacon(float x, float y, float r, Color color, Float alpha) {
        beacon(x, y, r, color, alpha, null, null);
    }

    /**
     * 绘制一个信标.<p>
     * 您可以像这样绘制一个信标 :
     * <blockquote><pre>
     *     {@code @Override}
     *     public void draw() {
     *         super.draw();
     *         float r = size * tilesize / 2f;
     *         beacon(2f);
     *         beacon(x, y, r, Tmp.c1.set(team.color), 0.7f, null, null);
     *     }
     * </pre></blockquote>
     * @param x     中心坐标 x
     * @param y     中心坐标 y
     * @param r     半径
     * @param color 颜色
     * @param alpha alpha 通道最大值
     * @param b     是否绘制当前面
     * @param icon  图标投影
     * @author NeilGreenFly
     * @see arc.func.Boolf3
     */
    public static void beacon(float x, float y, float r, Color color, float alpha, Boolf3<Float, Float, Integer> b, TextureRegion icon) {
        float dx = camera.position.x - x;
        float dy = camera.position.y - y;
        float hx = camera.position.x - dx * z;
        float hy = camera.position.y - dy * z;
        float hr = r * z;
        float len = (Mathf.len(dx, dy) - tilesize * 16) / 128f;
        float a = Math.min(len, alpha);
        float from = c1.set(color).a(Mathf.clamp(a)).toFloatBits();
        float to = c1.set(color).a(0).toFloatBits();
        if (a <= 0.01f) return;
        Draw.z(Layer.effect - 1); // Layer.flyingUnit + 1   Layer.blockOver
        for (int i = 0; i < 4; i += 1) {
            if ((d4x[i] * dx > r || d4y[i] * dy > r) && (b == null || b.get(x, y, i)))
                Fill.quad(
                        x + r * d8edge(i).x,
                        y + r * d8edge(i).y, from,
                        x + r * d8edge(i - 1).x,
                        y + r * d8edge(i - 1).y, from,
                        hx + hr * d8edge(i - 1).x,
                        hy + hr * d8edge(i - 1).y, to,
                        hx + hr * d8edge(i).x,
                        hy + hr * d8edge(i).y, to
                );
        }
        if (icon != null) {
            float iconSize = 320;
            float multiple = iconSize / Math.max(icon.width, icon.height);
            float d = z * 0.95f;
            Draw.z(Layer.effect);
            Lines.stroke(32);
            Draw.color(color, Mathf.clamp(a, 0, 0.3f));
            Lines.circle(camera.position.x - dx * d, camera.position.y - dy * d, iconSize);
            Draw.color(color, Mathf.clamp(a, 0, 0.5f));
            arcCircle(camera.position.x - dx * d, camera.position.y - dy * d, iconSize + 64, 6, 0.1f, 0.5f);
            d = z * 0.9f;
            Draw.color(color, Mathf.clamp(a, 0, 0.25f));
            arcCircle(camera.position.x - dx * d, camera.position.y - dy * d, iconSize / 2, 3, 0.16f, -0.5f);
            Draw.color();
            Draw.alpha(len);
            Draw.rect(icon, hx, hy, icon.width * multiple, icon.height * multiple);
        }
    }

    public static void drawProximity(int x, int y, int size, Color color) {
        Draw.color(color, 0.5f);
        for (var d : d4) Fill.square((x + d.x) * tilesize, (y + d.y) * tilesize, size * 2);
    }

    public static void drawPlaceText(String text, float x, float y, Color color) {
        if (renderer.pixelate) return;
        GlyphLayout layout = Pools.obtain(GlyphLayout.class, GlyphLayout::new);
        Font font = Fonts.outline;
        boolean ints = font.usesIntegerPositions();
        font.setUseIntegerPositions(false);
        font.getData().setScale(1f / 4f / Scl.scl(1f));
        font.setColor(color);
        layout.setText(font, text);
        font.draw(text, x, y + layout.height + 1, Align.center);
        font.setUseIntegerPositions(ints);
        font.getData().setScale(1f);
        Draw.reset();
        Pools.free(layout);
    }

}
