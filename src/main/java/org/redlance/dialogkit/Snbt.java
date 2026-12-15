package org.redlance.dialogkit;

import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.nbt.TagStringIO;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import org.jetbrains.annotations.ApiStatus;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * The SNBT of Adventure's custom click payloads, read and written as vanilla does since 1.21.5: lists may mix
 * types.
 */
@ApiStatus.Internal
public final class Snbt {
    private static final TagStringIO IO = TagStringIO.builder()
            .acceptHeterogeneousLists(true)
            .emitHeterogeneousLists(true)
            .build();

    private Snbt() {
    }

    /**
     * The tag a holder's SNBT stands for.
     *
     * @param holder the holder
     * @return the tag
     * @throws IllegalArgumentException if the SNBT does not parse
     */
    public static BinaryTag parse(BinaryTagHolder holder) {
        try {
            return IO.asTag(holder.string());
        } catch (IOException e) {
            throw new IllegalArgumentException("Not SNBT: " + holder.string(), e);
        }
    }

    /**
     * A holder of a tag's SNBT.
     *
     * @param tag the tag
     * @return the holder
     */
    public static BinaryTagHolder holder(BinaryTag tag) {
        try {
            return BinaryTagHolder.binaryTagHolder(IO.asString(tag));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
