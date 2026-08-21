package me.laz.identityswap.client.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class TextReplaceUtil {
    private TextReplaceUtil() {}

    public static Component replacePlayerName(Component original, String real, String fake) {

        if (!original.getString().contains(real)) return original;

        MutableComponent result;

        if (original.getSiblings().isEmpty()) {
            String own = original.getString();
            if (own.contains(real)) {
                result = Component.literal(own.replace(real, fake));
                result.setStyle(original.getStyle());
                return result;
            } else {
                return original;
            }
        } else {
            result = Component.literal("");
            result.setStyle(original.getStyle());
        }

        for (Component child : original.getSiblings()) {
            result.append(replacePlayerName(child, real, fake));
        }

        return result;
    }
}