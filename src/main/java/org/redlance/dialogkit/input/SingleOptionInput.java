package org.redlance.dialogkit.input;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import org.redlance.dialogkit.Checks;

import java.util.List;
import java.util.Objects;

/**
 * A button that cycles through options: vanilla's {@code SingleOptionInput}. Its value is the id of the option
 * chosen.
 *
 * @param width        the width of the button
 * @param entries      the options, at least one, at most one of them initial
 * @param label        the text that names the button
 * @param labelVisible whether the label is shown
 */
public record SingleOptionInput(int width, List<Entry> entries, Component label, boolean labelVisible) implements InputControl {
    /** The type it is written as. */
    public static final Key TYPE = Key.key(Key.MINECRAFT_NAMESPACE, "single_option");
    /** Whether the label is shown when nothing says otherwise. */
    public static final boolean DEFAULT_LABEL_VISIBLE = true;

    /**
     * Options, checked as vanilla's codec checks them.
     *
     * @throws IllegalArgumentException if the width is out of range, there are no options, or more than one is
     *                                  initial
     */
    public SingleOptionInput {
        Checks.width("width", width);
        entries = Checks.nonEmpty("entries", entries);
        Objects.requireNonNull(label, "label");
        if (entries.stream().filter(Entry::initial).count() > 1) {
            throw new IllegalArgumentException("At most one option may be initial");
        }
    }

    /**
     * Options on a button of the usual width, with its label shown.
     *
     * @param label   the text that names the button
     * @param entries the options, at least one, at most one of them initial
     */
    public SingleOptionInput(Component label, List<Entry> entries) {
        this(DEFAULT_WIDTH, entries, label, DEFAULT_LABEL_VISIBLE);
    }

    @Override
    public Key type() {
        return TYPE;
    }

    /**
     * One option: vanilla's {@code SingleOptionInput.Entry}.
     *
     * @param id      the value sent when it is chosen
     * @param display the text shown for it, or {@code null} to show its id
     * @param initial whether it is the one chosen to start with
     */
    public record Entry(String id, @Nullable Component display, boolean initial) {
        /** Whether the option is selected by default. */
        public static final boolean DEFAULT_INITIAL = false;

        /**
         * An option.
         */
        public Entry {
            Objects.requireNonNull(id, "id");
        }

        /**
         * An option shown by its id, not chosen to start with.
         *
         * @param id the value sent when it is chosen
         */
        public Entry(String id) {
            this(id, null, DEFAULT_INITIAL);
        }
    }
}
