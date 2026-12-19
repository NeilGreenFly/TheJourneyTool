package tjTool.ui;

import arc.graphics.Color;
import arc.graphics.Pixmap;
import arc.graphics.Pixmaps;
import arc.graphics.Texture;
import arc.graphics.g2d.TextureRegion;
import arc.scene.style.Drawable;
import arc.scene.style.TextureRegionDrawable;
import arc.util.Tmp;

import static arc.Core.atlas;
import static tjTool.TheJourney.theJourney;

public final class TjTexture {

    public static Texture hueTexture = Pixmaps.hueTexture(128, 1);
    public static TextureRegion hueRegion = new TextureRegion(hueTexture);
    public static TextureRegionDrawable hueDrawable = new TextureRegionDrawable(hueRegion);

    public static Drawable frame = atlas.drawable(theJourney.name + "-frame");
    public static Drawable pxFrame = atlas.drawable(theJourney.name + "-px-frame");
    public static Drawable pickerSliderKnobH = atlas.drawable(theJourney.name + "-picker-slider-knob-h");
    public static Drawable pickerSliderKnobHDown = atlas.drawable(theJourney.name + "-picker-slider-knob-h-down");
    public static Drawable pickerSliderKnobV = atlas.drawable(theJourney.name + "-picker-slider-knob-v");
    public static Drawable pickerSliderKnobVDown = atlas.drawable(theJourney.name + "-picker-slider-knob-v-down");

    public static void load() {
        // TODO 或许我应该统一在固定阶段加载
    }

    /**
     * 创建一个白色不透明度渐变纹理<p>
     * alpha: 1 -> 0
     * @param width 宽度 (分辨率)
     * @return gradientTexture
     * @author NeilGreenFly
     */
    public static Texture gradientTexture(int width) {
        var map = new Pixmap(width, 1);
        var color = Tmp.c1.set(Color.white);
        for (int i = 0; i < width; ++i) map.set(i, 0, color.a(1f - (float) i / width));
        return new Texture(map);
    }
}
