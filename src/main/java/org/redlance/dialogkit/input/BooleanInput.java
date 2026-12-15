package org.redlance.dialogkit.input;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import java.util.Objects;

/**
 * A checkbox: vanilla's {@code BooleanInput}. Its value is a boolean, or one of two texts when a command template
 * substitutes it.
 *
 * @param label   the text beside the checkbox
 * @param initial whether it starts checked
 * @param onTrue  the text a command template substitutes when it is checked
 * @param onFalse the text a command template substitutes when it is not
 */
public record BooleanInput(Component label, boolean initial, String onTrue, String onFalse) implements InputControl {
    /** The type it is written as. */
    public static final Key TYPE = Key.key(Key.MINECRAFT_NAMESPACE, "boolean");
    /** Whether a checkbox starts checked when nothing says otherwise. */
    public static final boolean DEFAULT_INITIAL = false;
    /** The text substituted for a checked box when nothing says otherwise. */
    public static final String DEFAULT_ON_TRUE = "true";
    /** The text substituted for an unchecked box when nothing says otherwise. */
    public static final String DEFAULT_ON_FALSE = "false";

    /**
     * A checkbox.
     */
    public BooleanInput {
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(onTrue, "onTrue");
        Objects.requireNonNull(onFalse, "onFalse");
    }

    /**
     * An unchecked box substituting {@code true} and {@code false}.
     *
     * @param label the text beside the checkbox
     */
    public BooleanInput(Component label) {
        this(label, DEFAULT_INITIAL, DEFAULT_ON_TRUE, DEFAULT_ON_FALSE);
    }

    @Override
    public Key type() {
        return TYPE;
    }
}
