package org.redlance.dialogkit;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

/**
 * A dialog with buttons of its own, laid out in columns beneath its body: vanilla's {@code MultiActionDialog}.
 *
 * @param common     the title, body, inputs and behaviour
 * @param actions    the buttons, at least one
 * @param exitAction the button beneath the others that leaves the dialog, also run by escape, or {@code null}
 * @param columns    how many columns the buttons are laid out in, at least one
 */
public record MultiActionDialog(CommonDialogData common, List<ActionButton> actions, @Nullable ActionButton exitAction, int columns)
        implements ButtonListDialog {
    /** The type it is written as. */
    public static final Key TYPE = Key.key(Key.MINECRAFT_NAMESPACE, "multi_action");

    /**
     * A multi-action dialog, checked as vanilla's codec checks it.
     *
     * @throws IllegalArgumentException if there are no buttons, or the columns are out of range
     */
    public MultiActionDialog {
        Objects.requireNonNull(common, "common");
        actions = Checks.nonEmpty("actions", actions);
        Checks.positive("columns", columns);
    }

    /**
     * Buttons in the usual two columns, with no button beneath them.
     *
     * @param common  the title, body, inputs and behaviour
     * @param actions the buttons, at least one
     */
    public MultiActionDialog(CommonDialogData common, List<ActionButton> actions) {
        this(common, actions, null, DEFAULT_COLUMNS);
    }

    @Override
    public Key type() {
        return TYPE;
    }
}
