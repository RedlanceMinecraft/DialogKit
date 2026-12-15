package org.redlance.dialogkit.input;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import org.redlance.dialogkit.Checks;

import java.util.Objects;

/**
 * A slider over a range of numbers: vanilla's {@code NumberRangeInput}. Its value is the number chosen.
 *
 * @param width       the width of the slider
 * @param label       the text that names the slider
 * @param labelFormat the translation key the slider's text is made with, from the label and the value
 * @param start       the number at the slider's left end
 * @param end         the number at the slider's right end
 * @param initial     the number it starts at, within the range, or {@code null} for its middle
 * @param step        the step the number moves in, above zero, or {@code null} for no step
 */
public record NumberRangeInput(int width, Component label, String labelFormat, float start, float end, @Nullable Float initial, @Nullable Float step)
        implements InputControl {
    /** The type it is written as. */
    public static final Key TYPE = Key.key(Key.MINECRAFT_NAMESPACE, "number_range");
    /** The translation key the slider's text is made with when nothing says otherwise. */
    public static final String DEFAULT_LABEL_FORMAT = "options.generic_value";

    /**
     * A slider, checked as vanilla's codec checks it.
     *
     * @throws IllegalArgumentException if the width or the initial number is out of range, or the step is not above
     *                                  zero
     */
    public NumberRangeInput {
        Checks.width("width", width);
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(labelFormat, "labelFormat");
        if (step != null && !(step > 0)) {
            throw new IllegalArgumentException("step must be above zero, was " + step);
        }
        if (initial != null && (initial < Math.min(start, end) || initial > Math.max(start, end))) {
            throw new IllegalArgumentException("initial " + initial + " is outside the range from " + start + " to " + end);
        }
    }

    /**
     * A slider of the usual width and text, starting in the middle, without a step.
     *
     * @param label the text that names the slider
     * @param start the number at the slider's left end
     * @param end   the number at the slider's right end
     */
    public NumberRangeInput(Component label, float start, float end) {
        this(DEFAULT_WIDTH, label, DEFAULT_LABEL_FORMAT, start, end, null, null);
    }

    @Override
    public Key type() {
        return TYPE;
    }
}
