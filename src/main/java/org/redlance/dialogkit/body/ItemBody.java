package org.redlance.dialogkit.body;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;
import org.redlance.dialogkit.Checks;

import java.util.Objects;

/**
 * An item, drawn in a box, with text beside it: vanilla's {@code ItemBody}.
 *
 * @param item            the item
 * @param description     the text beside it, or {@code null} for none
 * @param showDecorations whether the count and the durability bar are drawn over it
 * @param showTooltip     whether hovering it shows its tooltip
 * @param width           the width of the box it is drawn in, from 1 to 256
 * @param height          the height of the box it is drawn in, from 1 to 256
 */
public record ItemBody(ItemStackTemplate item, @Nullable PlainMessageBody description, boolean showDecorations, boolean showTooltip, int width, int height)
        implements DialogBody {
    /** The type it is written as. */
    public static final Key TYPE = Key.key(Key.MINECRAFT_NAMESPACE, "item");
    /** The largest the box may be either way. */
    public static final int MAX_SIZE = 256;
    /** The size of the box either way when nothing says otherwise. */
    public static final int DEFAULT_SIZE = 16;
    /** Whether the count and the durability bar are drawn when nothing says otherwise. */
    public static final boolean DEFAULT_SHOW_DECORATIONS = true;
    /** Whether hovering shows the tooltip when nothing says otherwise. */
    public static final boolean DEFAULT_SHOW_TOOLTIP = true;

    /**
     * An item body, checked as vanilla's codec checks it.
     *
     * @throws IllegalArgumentException if the width or the height is out of range
     */
    public ItemBody {
        Objects.requireNonNull(item, "item");
        Checks.range("width", width, 1, MAX_SIZE);
        Checks.range("height", height, 1, MAX_SIZE);
    }

    /**
     * The item alone, drawn as vanilla draws it when nothing is said.
     *
     * @param item the item
     */
    public ItemBody(ItemStackTemplate item) {
        this(item, null, DEFAULT_SHOW_DECORATIONS, DEFAULT_SHOW_TOOLTIP, DEFAULT_SIZE, DEFAULT_SIZE);
    }

    @Override
    public Key type() {
        return TYPE;
    }
}
