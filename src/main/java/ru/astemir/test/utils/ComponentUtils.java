package ru.astemir.test.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

public class ComponentUtils {

    public static Component text(String text, TextColor color){
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }

    public static Component gradient(String text, TextColor from, TextColor to){
        TextComponent.Builder builder = Component.text();
        int length = text.length();
        for (int i = 0; i < length; i++) {
            float phase = length > 1 ? (float) i / (length - 1) : 0.0f;
            builder.append(Component.text(text.charAt(i), TextColor.lerp(phase, from, to)));
        }
        return builder.build().decoration(TextDecoration.ITALIC, false);
    }
}
