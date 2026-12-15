package org.redlance.dialogkit;

import org.jetbrains.annotations.Nullable;

/**
 * A dialog laid out as columns of buttons, with one more beneath them that leaves it: vanilla's
 * {@code ButtonListDialog}.
 */
public interface ButtonListDialog extends Dialog {
    /** How many columns the buttons are laid out in when nothing says otherwise. */
    int DEFAULT_COLUMNS = 2;

    /**
     * How many columns the buttons are laid out in.
     *
     * @return the column count, at least one
     */
    int columns();

    /**
     * The button beneath the others, which is also what leaving the dialog with escape does.
     *
     * @return the button, or {@code null} for none
     */
    @Nullable ActionButton exitAction();
}
