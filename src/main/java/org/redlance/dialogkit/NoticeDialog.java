package org.redlance.dialogkit;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import java.util.Objects;

/**
 * A dialog with a single button beneath its body: vanilla's {@code NoticeDialog}. Leaving it with escape runs
 * what the button runs.
 *
 * @param common the title, body, inputs and behaviour
 * @param action the button
 */
public record NoticeDialog(CommonDialogData common, ActionButton action) implements Dialog {
    /** The type it is written as. */
    public static final Key TYPE = Key.key(Key.MINECRAFT_NAMESPACE, "notice");
    /** The button when nothing says otherwise: "OK", doing nothing but the dialog's after action. */
    public static final ActionButton DEFAULT_ACTION = new ActionButton(Component.translatable("gui.ok"), null);

    /**
     * A notice.
     */
    public NoticeDialog {
        Objects.requireNonNull(common, "common");
        Objects.requireNonNull(action, "action");
    }

    /**
     * A notice with the usual "OK" button.
     *
     * @param common the title, body, inputs and behaviour
     */
    public NoticeDialog(CommonDialogData common) {
        this(common, DEFAULT_ACTION);
    }

    @Override
    public Key type() {
        return TYPE;
    }
}
