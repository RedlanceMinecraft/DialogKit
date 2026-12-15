package org.redlance.dialogkit.action;

import net.kyori.adventure.key.Key;
import org.redlance.dialogkit.Checks;

import java.util.Objects;

/**
 * A command made from the dialog's inputs and run: vanilla's {@code CommandTemplate}. Each {@code $(key)} in the
 * template is replaced with the value of the input under that key.
 *
 * <p>It is checked as vanilla's {@code StringTemplate} parses it: at least one variable, each closed and named
 * with letters, digits and underscores.</p>
 *
 * @param template the command, with at least one {@code $(key)} in it
 */
public record CommandTemplate(String template) implements Action {
    /** The type it is written as. */
    public static final Key TYPE = Key.key(Key.MINECRAFT_NAMESPACE, "dynamic/run_command");

    /**
     * A command template, checked as vanilla parses it.
     *
     * @throws IllegalArgumentException if it has no variable, an unclosed one or one misnamed
     */
    public CommandTemplate {
        Objects.requireNonNull(template, "template");

        boolean anyVariable = false;
        int index = template.indexOf('$');
        while (index != -1) {
            if (index != template.length() - 1 && template.charAt(index + 1) == '(') {
                int end = template.indexOf(')', index + 1);
                if (end == -1) {
                    throw new IllegalArgumentException("Unterminated variable in " + template);
                }

                String variable = template.substring(index + 2, end);
                if (!Checks.isVariableName(variable)) {
                    throw new IllegalArgumentException("A variable is named with letters, digits and underscores, not '" + variable + "'");
                }
                anyVariable = true;
                index = template.indexOf('$', end + 1);
            } else {
                index = template.indexOf('$', index + 1);
            }
        }

        if (!anyVariable) {
            throw new IllegalArgumentException("A command template needs at least one $(key): " + template);
        }
    }

    @Override
    public Key type() {
        return TYPE;
    }
}
