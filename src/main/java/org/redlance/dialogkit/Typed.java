package org.redlance.dialogkit;

import net.kyori.adventure.key.Key;

/**
 * Something vanilla tells apart by a {@code type} field naming an entry of one of its registries: a dialog, a
 * dialog body, an input control or an action. A type of one's own is registered with the
 * {@link org.redlance.dialogkit.serializer.DialogSerializer} under the key it answers here.
 */
public interface Typed {
    /**
     * The registry entry this is written as: the {@code type} field of its JSON.
     *
     * @return the type
     */
    Key type();
}
