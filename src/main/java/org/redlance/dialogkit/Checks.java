package org.redlance.dialogkit;

import org.jetbrains.annotations.ApiStatus;

import java.util.List;

/**
 * The checks vanilla's codecs make, so that what a client would refuse to read is refused when it is built.
 */
@ApiStatus.Internal
public final class Checks {
    /** The narrowest a button, an input or a message may be: vanilla's {@code Dialog.WIDTH_CODEC}. */
    public static final int MIN_WIDTH = 1;
    /** The widest a button, an input or a message may be: vanilla's {@code Dialog.WIDTH_CODEC}. */
    public static final int MAX_WIDTH = 1024;

    private Checks() {
    }

    /**
     * A width as vanilla's {@code Dialog.WIDTH_CODEC} takes it.
     *
     * @param name  the field, for the message
     * @param width the width
     * @return the width
     */
    public static int width(String name, int width) {
        return range(name, width, MIN_WIDTH, MAX_WIDTH);
    }

    /**
     * A value within an inclusive range.
     *
     * @param name  the field, for the message
     * @param value the value
     * @param min   the least it may be
     * @param max   the most it may be
     * @return the value
     */
    public static int range(String name, int value, int min, int max) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(name + " must be between " + min + " and " + max + ", was " + value);
        }
        return value;
    }

    /**
     * A value above zero, as vanilla's {@code ExtraCodecs.POSITIVE_INT} takes it.
     *
     * @param name  the field, for the message
     * @param value the value
     * @return the value
     */
    public static int positive(String name, int value) {
        return range(name, value, 1, Integer.MAX_VALUE);
    }

    /**
     * A list with something in it, copied so that it cannot change behind the record holding it.
     *
     * @param name the field, for the message
     * @param list the list
     * @param <T>  the element type
     * @return an unmodifiable copy of the list
     */
    public static <T> List<T> nonEmpty(String name, List<T> list) {
        if (list.isEmpty()) {
            throw new IllegalArgumentException(name + " must not be empty");
        }
        return List.copyOf(list);
    }

    /**
     * A name a command template can substitute, as vanilla's {@code StringTemplate.isValidVariableName} takes it:
     * letters, digits and underscores. Input keys are such names.
     *
     * @param name the name
     * @return whether vanilla takes it
     */
    public static boolean isVariableName(String name) {
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '_') {
                return false;
            }
        }
        return true;
    }

    /**
     * Text a command may carry, as vanilla's {@code ExtraCodecs.CHAT_STRING} takes it: no section sign, no
     * control characters, no delete.
     *
     * @param name  the field, for the message
     * @param value the text
     * @return the text
     */
    public static String chatString(String name, String value) {
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '§' || c < ' ' || c == '\u007f') {
                throw new IllegalArgumentException(name + " has a character a command may not carry: U+" + String.format("%04X", (int) c));
            }
        }
        return value;
    }
}
