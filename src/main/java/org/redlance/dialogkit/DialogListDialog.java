package org.redlance.dialogkit;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * A dialog with a button leading to each of a set of dialogs: vanilla's {@code DialogListDialog}. Each button is
 * named after its dialog's external title.
 *
 * @param common      the title, body, inputs and behaviour
 * @param dialogs     the dialogs it leads to
 * @param exitAction  the button beneath the others that leaves the dialog, also run by escape, or {@code null}
 * @param columns     how many columns the buttons are laid out in, at least one
 * @param buttonWidth the width of each dialog's button
 */
public record DialogListDialog(CommonDialogData common, DialogSet dialogs, @Nullable ActionButton exitAction, int columns, int buttonWidth)
        implements ButtonListDialog {
    /** The type it is written as. */
    public static final Key TYPE = Key.key(Key.MINECRAFT_NAMESPACE, "dialog_list");

    /**
     * A dialog list, checked as vanilla's codec checks it.
     *
     * @throws IllegalArgumentException if the columns or the button width are out of range
     */
    public DialogListDialog {
        Objects.requireNonNull(common, "common");
        Objects.requireNonNull(dialogs, "dialogs");
        Checks.positive("columns", columns);
        Checks.width("buttonWidth", buttonWidth);
    }

    /**
     * Buttons to the dialogs in the usual two columns of the usual width, with no button beneath them.
     *
     * @param common  the title, body, inputs and behaviour
     * @param dialogs the dialogs it leads to
     */
    public DialogListDialog(CommonDialogData common, DialogSet dialogs) {
        this(common, dialogs, null, DEFAULT_COLUMNS, ActionButton.DEFAULT_WIDTH);
    }

    @Override
    public Key type() {
        return TYPE;
    }
}
