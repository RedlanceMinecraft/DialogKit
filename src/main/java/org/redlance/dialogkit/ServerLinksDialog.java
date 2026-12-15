package org.redlance.dialogkit;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * A dialog with a button for each of the links the server sent the client: vanilla's {@code ServerLinksDialog}.
 *
 * @param common      the title, body, inputs and behaviour
 * @param exitAction  the button beneath the links that leaves the dialog, also run by escape, or {@code null}
 * @param columns     how many columns the links are laid out in, at least one
 * @param buttonWidth the width of each link's button
 */
public record ServerLinksDialog(CommonDialogData common, @Nullable ActionButton exitAction, int columns, int buttonWidth)
        implements ButtonListDialog {
    /** The type it is written as. */
    public static final Key TYPE = Key.key(Key.MINECRAFT_NAMESPACE, "server_links");

    /**
     * A server links dialog, checked as vanilla's codec checks it.
     *
     * @throws IllegalArgumentException if the columns or the button width are out of range
     */
    public ServerLinksDialog {
        Objects.requireNonNull(common, "common");
        Checks.positive("columns", columns);
        Checks.width("buttonWidth", buttonWidth);
    }

    /**
     * The links in the usual two columns of the usual width, with no button beneath them.
     *
     * @param common the title, body, inputs and behaviour
     */
    public ServerLinksDialog(CommonDialogData common) {
        this(common, null, DEFAULT_COLUMNS, ActionButton.DEFAULT_WIDTH);
    }

    @Override
    public Key type() {
        return TYPE;
    }
}
