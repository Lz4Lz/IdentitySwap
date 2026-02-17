package me.laz.identityswap.client.util;

import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public final class TextReplaceUtil {
    private TextReplaceUtil() {}

    public static Text replacePlayerName(Text original, String real, String fake) {

        if (!original.getString().contains(real)) return original;

        MutableText result;

        if (original.getSiblings().isEmpty()) {
            String own = original.getString();
            if (own.contains(real)) {
                result = Text.literal(own.replace(real, fake));
                result.setStyle(original.getStyle());
                return result;
            } else {
                return original;
            }
        } else {
            result = Text.literal("");
            result.setStyle(original.getStyle());
        }

        for (Text child : original.getSiblings()) {
            result.append(replacePlayerName(child, real, fake));
        }

        return result;
    }
}