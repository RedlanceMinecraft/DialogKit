package org.redlance.dialogkit;

import net.kyori.adventure.dialog.DialogLike;

/**
 * A dialog as vanilla's {@code Dialog} has it: the part every type shares, and what its type adds.
 *
 * <p>It is an Adventure {@link DialogLike}, so it fits wherever Adventure takes one, a
 * {@link net.kyori.adventure.text.event.ClickEvent#showDialog(DialogLike) show_dialog} click among them.</p>
 */
public interface Dialog extends DialogLike, Typed {
    /**
     * The title, the body, the inputs and the behaviour every dialog has.
     *
     * @return the common part
     */
    CommonDialogData common();
}
