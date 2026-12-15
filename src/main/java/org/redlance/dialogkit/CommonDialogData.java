package org.redlance.dialogkit;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import org.redlance.dialogkit.body.DialogBody;
import org.redlance.dialogkit.input.Input;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * What every dialog has, whatever its type: vanilla's {@code CommonDialogData}.
 *
 * @param title              the title, shown above the body
 * @param externalTitle      the name buttons leading to this dialog show, or {@code null} to show the title
 * @param canCloseWithEscape whether escape leaves the dialog, running what leaving it runs
 * @param pause              whether the dialog pauses a singleplayer game
 * @param afterAction        what the client does with the dialog once one of its buttons has run
 * @param body               what the dialog shows, top to bottom
 * @param inputs             what the dialog asks for, beneath the body
 */
public record CommonDialogData(
        Component title,
        @Nullable Component externalTitle,
        boolean canCloseWithEscape,
        boolean pause,
        AfterAction afterAction,
        List<DialogBody> body,
        List<Input> inputs
) {
    /** Whether escape leaves a dialog when nothing says otherwise. */
    public static final boolean DEFAULT_CAN_CLOSE_WITH_ESCAPE = true;
    /** Whether a dialog pauses a singleplayer game when nothing says otherwise. */
    public static final boolean DEFAULT_PAUSE = true;
    /** What the client does after a button when nothing says otherwise. */
    public static final AfterAction DEFAULT_AFTER_ACTION = AfterAction.CLOSE;

    /**
     * The common part of a dialog, checked as vanilla's codec checks it.
     *
     * @throws IllegalArgumentException if it pauses the game with an after action that does not let it go on
     */
    public CommonDialogData {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(afterAction, "afterAction");
        body = List.copyOf(body);
        inputs = List.copyOf(inputs);
        if (pause && !afterAction.willUnpause()) {
            throw new IllegalArgumentException("A dialog that pauses the game must use an after_action that unpauses it, not " + afterAction.serializedName());
        }
    }

    /**
     * A dialog with only a title, everything else as vanilla has it when nothing is said.
     *
     * @param title the title
     */
    public CommonDialogData(Component title) {
        this(title, null, DEFAULT_CAN_CLOSE_WITH_ESCAPE, DEFAULT_PAUSE, DEFAULT_AFTER_ACTION, List.of(), List.of());
    }

    /**
     * Starts the common part of a dialog with the given title.
     *
     * @param title the title
     * @return a builder with everything but the title as vanilla has it when nothing is said
     */
    public static Builder builder(Component title) {
        return new Builder(title);
    }

    /**
     * Builds the common part of a dialog a field at a time.
     */
    public static final class Builder {
        private final Component title;
        private @Nullable Component externalTitle;
        private boolean canCloseWithEscape = DEFAULT_CAN_CLOSE_WITH_ESCAPE;
        private boolean pause = DEFAULT_PAUSE;
        private AfterAction afterAction = DEFAULT_AFTER_ACTION;
        private final List<DialogBody> body = new ArrayList<>();
        private final List<Input> inputs = new ArrayList<>();

        private Builder(Component title) {
            this.title = Objects.requireNonNull(title, "title");
        }

        /**
         * Sets the name buttons leading to this dialog show.
         *
         * @param externalTitle the name, or {@code null} to show the title
         * @return this builder
         */
        public Builder externalTitle(@Nullable Component externalTitle) {
            this.externalTitle = externalTitle;
            return this;
        }

        /**
         * Sets whether escape leaves the dialog.
         *
         * @param canCloseWithEscape whether it does
         * @return this builder
         */
        public Builder canCloseWithEscape(boolean canCloseWithEscape) {
            this.canCloseWithEscape = canCloseWithEscape;
            return this;
        }

        /**
         * Sets whether the dialog pauses a singleplayer game.
         *
         * @param pause whether it does
         * @return this builder
         */
        public Builder pause(boolean pause) {
            this.pause = pause;
            return this;
        }

        /**
         * Sets what the client does with the dialog once one of its buttons has run.
         *
         * @param afterAction what it does
         * @return this builder
         */
        public Builder afterAction(AfterAction afterAction) {
            this.afterAction = Objects.requireNonNull(afterAction, "afterAction");
            return this;
        }

        /**
         * Adds to what the dialog shows.
         *
         * @param body the elements, top to bottom
         * @return this builder
         */
        public Builder body(DialogBody... body) {
            this.body.addAll(List.of(body));
            return this;
        }

        /**
         * Adds to what the dialog asks for.
         *
         * @param inputs the inputs, top to bottom
         * @return this builder
         */
        public Builder inputs(Input... inputs) {
            this.inputs.addAll(List.of(inputs));
            return this;
        }

        /**
         * Builds the common part.
         *
         * @return the common part
         */
        public CommonDialogData build() {
            return new CommonDialogData(this.title, this.externalTitle, this.canCloseWithEscape, this.pause, this.afterAction, this.body, this.inputs);
        }
    }
}
