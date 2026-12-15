package org.redlance.dialogkit.input;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import org.redlance.dialogkit.Checks;

import java.util.Objects;

/**
 * A text field: vanilla's {@code TextInput}. Its value is the text entered.
 *
 * @param width        the width of the field
 * @param label        the text that names the field
 * @param labelVisible whether the label is shown
 * @param initial      the text the field starts with, no longer than {@code maxLength}
 * @param maxLength    the most characters the field takes, at least one
 * @param multiline    how the field spans lines, or {@code null} for a single line
 */
public record TextInput(int width, Component label, boolean labelVisible, String initial, int maxLength, @Nullable Multiline multiline)
        implements InputControl {
    /** The type it is written as. */
    public static final Key TYPE = Key.key(Key.MINECRAFT_NAMESPACE, "text");
    /** Whether the label is shown when nothing says otherwise. */
    public static final boolean DEFAULT_LABEL_VISIBLE = true;
    /** The text a field starts with when nothing says otherwise. */
    public static final String DEFAULT_INITIAL = "";
    /** The most characters a field takes when nothing says otherwise. */
    public static final int DEFAULT_MAX_LENGTH = 32;

    /**
     * A text field, checked as vanilla's codec checks it.
     *
     * @throws IllegalArgumentException if the width or the length is out of range, or the initial text is longer
     *                                  than the length
     */
    public TextInput {
        Checks.width("width", width);
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(initial, "initial");
        Checks.positive("maxLength", maxLength);
        if (initial.length() > maxLength) {
            throw new IllegalArgumentException("The initial text is longer than maxLength " + maxLength);
        }
    }

    /**
     * A single-line field of the usual width and length, starting empty, with its label shown.
     *
     * @param label the text that names the field
     */
    public TextInput(Component label) {
        this(DEFAULT_WIDTH, label, DEFAULT_LABEL_VISIBLE, DEFAULT_INITIAL, DEFAULT_MAX_LENGTH, null);
    }

    @Override
    public Key type() {
        return TYPE;
    }

    /**
     * How a field spans lines: vanilla's {@code TextInput.MultilineOptions}.
     *
     * @param maxLines the most lines it takes, or {@code null} for no limit
     * @param height   its height, from 1 to 512, or {@code null} for as tall as its lines
     */
    public record Multiline(@Nullable Integer maxLines, @Nullable Integer height) {
        /** The tallest a field may be. */
        public static final int MAX_HEIGHT = 512;

        /**
         * How a field spans lines, checked as vanilla's codec checks it.
         *
         * @throws IllegalArgumentException if the line count or the height is out of range
         */
        public Multiline {
            if (maxLines != null) {
                Checks.positive("maxLines", maxLines);
            }
            if (height != null) {
                Checks.range("height", height, 1, MAX_HEIGHT);
            }
        }
    }
}
