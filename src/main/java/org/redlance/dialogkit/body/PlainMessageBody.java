package org.redlance.dialogkit.body;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.redlance.dialogkit.Checks;

import java.util.Objects;

/**
 * Text, wrapped to a width: vanilla's {@code PlainMessage}.
 *
 * @param contents the text
 * @param width    the width it is wrapped to
 */
public record PlainMessageBody(Component contents, int width) implements DialogBody {
    /** The type it is written as. */
    public static final Key TYPE = Key.key(Key.MINECRAFT_NAMESPACE, "plain_message");
    /** The width text is wrapped to when nothing says otherwise. */
    public static final int DEFAULT_WIDTH = 200;

    /**
     * Text, checked as vanilla's codec checks it.
     *
     * @throws IllegalArgumentException if the width is out of range
     */
    public PlainMessageBody {
        Objects.requireNonNull(contents, "contents");
        Checks.width("width", width);
    }

    /**
     * Text wrapped to the usual width.
     *
     * @param contents the text
     */
    public PlainMessageBody(Component contents) {
        this(contents, DEFAULT_WIDTH);
    }

    @Override
    public Key type() {
        return TYPE;
    }
}
