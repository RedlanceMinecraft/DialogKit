package org.redlance.dialogkit.input;

import org.redlance.dialogkit.Checks;

import java.util.Objects;

/**
 * Something a dialog asks for: vanilla's {@code Input}, a control and the key its value is sent under.
 *
 * @param key     the key its value is sent under, and the name a command template substitutes it for: letters,
 *                digits and underscores
 * @param control the control it is entered with
 */
public record Input(String key, InputControl control) {
    /**
     * An input, its key checked as vanilla checks it.
     *
     * @throws IllegalArgumentException if the key has a character other than a letter, a digit or an underscore
     */
    public Input {
        Objects.requireNonNull(control, "control");
        if (!Checks.isVariableName(key)) {
            throw new IllegalArgumentException("An input key is letters, digits and underscores, not '" + key + "'");
        }
    }
}
