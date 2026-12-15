package org.redlance.dialogkit;

import net.kyori.adventure.key.Key;

import java.util.Objects;

/**
 * A dialog with two buttons beneath its body, a yes and a no: vanilla's {@code ConfirmationDialog}. Leaving it
 * with escape runs what the no runs.
 *
 * @param common    the title, body, inputs and behaviour
 * @param yesButton the button that agrees
 * @param noButton  the button that declines
 */
public record ConfirmationDialog(CommonDialogData common, ActionButton yesButton, ActionButton noButton) implements Dialog {
    /** The type it is written as. */
    public static final Key TYPE = Key.key(Key.MINECRAFT_NAMESPACE, "confirmation");

    /**
     * A confirmation.
     */
    public ConfirmationDialog {
        Objects.requireNonNull(common, "common");
        Objects.requireNonNull(yesButton, "yesButton");
        Objects.requireNonNull(noButton, "noButton");
    }

    @Override
    public Key type() {
        return TYPE;
    }
}
