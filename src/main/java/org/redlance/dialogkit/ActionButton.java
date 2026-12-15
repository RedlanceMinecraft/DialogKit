package org.redlance.dialogkit;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import org.redlance.dialogkit.action.Action;

import java.util.Objects;

/**
 * A button of a dialog: vanilla's {@code ActionButton}, with its {@code CommonButtonData} in place.
 *
 * @param label   the text on the button
 * @param tooltip the text shown when the button is hovered, or {@code null} for none
 * @param width   the width of the button
 * @param action  what pressing the button does, or {@code null} for nothing but the dialog's after action
 */
public record ActionButton(Component label, @Nullable Component tooltip, int width, @Nullable Action action) {
    /** The width of a button when nothing says otherwise. */
    public static final int DEFAULT_WIDTH = 150;

    /**
     * A button, checked as vanilla's codec checks it.
     *
     * @throws IllegalArgumentException if the width is out of range
     */
    public ActionButton {
        Objects.requireNonNull(label, "label");
        Checks.width("width", width);
    }

    /**
     * A button of the usual width, without a tooltip.
     *
     * @param label  the text on the button
     * @param action what pressing the button does, or {@code null} for nothing but the dialog's after action
     */
    public ActionButton(Component label, @Nullable Action action) {
        this(label, null, DEFAULT_WIDTH, action);
    }
}
