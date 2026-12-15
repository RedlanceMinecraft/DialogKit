package org.redlance.dialogkit;

import org.jetbrains.annotations.Nullable;

/**
 * What the client does with a dialog once one of its buttons has run: vanilla's {@code DialogAction}, the
 * {@code after_action} of a dialog.
 */
public enum AfterAction {
    /** The dialog closes, back to the screen it was opened over. */
    CLOSE("close"),
    /** The dialog stays open. */
    NONE("none"),
    /** The dialog gives way to a screen that waits for the server to say what comes next. */
    WAIT_FOR_RESPONSE("wait_for_response");

    private final String serializedName;

    AfterAction(String serializedName) {
        this.serializedName = serializedName;
    }

    /**
     * The name vanilla writes it with.
     *
     * @return the name
     */
    public String serializedName() {
        return this.serializedName;
    }

    /**
     * Whether a dialog that paused the game lets it go on afterwards. A dialog that pauses must use one that does.
     *
     * @return whether the game goes on
     */
    public boolean willUnpause() {
        return this != NONE;
    }

    /**
     * The one vanilla writes with {@code name}.
     *
     * @param name the name
     * @return the action, or {@code null} for a name vanilla does not know
     */
    public static @Nullable AfterAction bySerializedName(String name) {
        for (AfterAction action : values()) {
            if (action.serializedName.equals(name)) {
                return action;
            }
        }
        return null;
    }
}
