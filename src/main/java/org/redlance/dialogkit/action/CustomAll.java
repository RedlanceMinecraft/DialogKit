package org.redlance.dialogkit.action;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.nbt.EndBinaryTag;
import net.kyori.adventure.nbt.ListBinaryTag;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * A custom click carrying every input of the dialog: vanilla's {@code CustomAll}. The client sends it with a
 * compound payload of {@code additions} and, over them, each input's value under its key.
 *
 * @param id        the custom click's id
 * @param additions what the payload holds besides the inputs, or {@code null} for nothing
 */
public record CustomAll(Key id, @Nullable CompoundBinaryTag additions) implements Action {
    /** The type it is written as. */
    public static final Key TYPE = Key.key(Key.MINECRAFT_NAMESPACE, "dynamic/custom");

    /**
     * A custom click carrying the inputs.
     *
     * @throws IllegalArgumentException if the additions contain an end tag
     */
    public CustomAll {
        Objects.requireNonNull(id, "id");
        if (additions != null) {
            checkPayload(additions);
        }
    }

    private static void checkPayload(BinaryTag tag) {
        if (tag instanceof EndBinaryTag) {
            throw new IllegalArgumentException("An end tag cannot be a payload value");
        }
        if (tag instanceof CompoundBinaryTag compound) {
            compound.forEach(entry -> checkPayload(entry.getValue()));
        } else if (tag instanceof ListBinaryTag list) {
            list.forEach(CustomAll::checkPayload);
        }
    }

    /**
     * A custom click carrying the inputs alone.
     *
     * @param id the custom click's id
     */
    public CustomAll(Key id) {
        this(id, null);
    }

    @Override
    public Key type() {
        return TYPE;
    }
}
