package tjTool.ui;

import arc.scene.ui.Button;
import arc.scene.ui.Slider;
import mindustry.gen.Tex;

/** @see Tex#loadStyles() */
public final class TjStyles {
    public static Button.ButtonStyle noneButton = new Button.ButtonStyle();
    public static Slider.SliderStyle pickerSliderH = new Slider.SliderStyle() {{
        background = TjTexture.pxFrame;
        knob = TjTexture.pickerSliderKnobH;
        knobDown = TjTexture.pickerSliderKnobHDown;
    }};
    public static Slider.SliderStyle pickerSliderV = new Slider.SliderStyle() {{
        background = TjTexture.pxFrame;
        knob = TjTexture.pickerSliderKnobV;
        knobDown = TjTexture.pickerSliderKnobVDown;
    }};
}
