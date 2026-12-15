package org.redlance.dialogkit;

import net.kyori.adventure.dialog.DialogLike;
import net.kyori.adventure.key.Key;

import java.util.Objects;

/**
 * A dialog the client already holds in its dialog registry, from a data pack or the game itself, named by its
 * key instead of written out.
 *
 * @param key the dialog's registry key
 */
public record DialogKey(Key key) implements DialogLike {
    /**
     * A dialog named by its key.
     */
    public DialogKey {
        Objects.requireNonNull(key, "key");
    }
}
