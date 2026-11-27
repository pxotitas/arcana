package arcana.px.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

public final class Text {
    private static final String[] NUMERALS = {"0", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};

    private Text() {
    }

    public static Component plain(String text, TextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }

    public static Component gray(String text) {
        return plain(text, NamedTextColor.GRAY);
    }

    public static Component info(String text) {
        return Component.text(text, NamedTextColor.GRAY);
    }

    public static Component error(String text) {
        return Component.text(text, NamedTextColor.RED);
    }

    public static String roman(int value) {
        return value >= 0 && value < NUMERALS.length ? NUMERALS[value] : String.valueOf(value);
    }
}
