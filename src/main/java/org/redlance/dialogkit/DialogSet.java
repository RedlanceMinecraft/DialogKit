package org.redlance.dialogkit;

import net.kyori.adventure.dialog.DialogLike;
import net.kyori.adventure.key.Key;

import java.util.List;
import java.util.Objects;

/**
 * The dialogs a {@link DialogListDialog} leads to: vanilla's {@code HolderSet<Dialog>}, either a tag of the
 * client's dialog registry or the dialogs themselves.
 */
public sealed interface DialogSet {
    /**
     * The dialogs of a tag of the client's dialog registry.
     *
     * @param tag the tag's key, without the {@code #}
     * @return the set
     */
    static DialogSet tag(Key tag) {
        return new Tag(tag);
    }

    /**
     * The given dialogs.
     *
     * @param dialogs the dialogs, each a {@link Dialog} or a {@link DialogKey}
     * @return the set
     */
    static DialogSet of(DialogLike... dialogs) {
        return new Direct(List.of(dialogs));
    }

    /**
     * The dialogs of a tag of the client's dialog registry.
     *
     * @param tag the tag's key, without the {@code #}
     */
    record Tag(Key tag) implements DialogSet {
        /**
         * The dialogs of a tag.
         */
        public Tag {
            Objects.requireNonNull(tag, "tag");
        }
    }

    /**
     * Dialogs listed one by one.
     *
     * @param dialogs the dialogs, each a {@link Dialog} written out or a {@link DialogKey} the client holds
     */
    record Direct(List<DialogLike> dialogs) implements DialogSet {
        /**
         * Dialogs listed one by one.
         *
         * @throws IllegalArgumentException if one is neither a {@link Dialog} nor a {@link DialogKey}
         */
        public Direct {
            for (DialogLike dialog : dialogs) {
                if (!(dialog instanceof Dialog) && !(dialog instanceof DialogKey)) {
                    throw new IllegalArgumentException("A dialog set holds dialogs and dialog keys, not " + dialog.getClass().getName());
                }
            }
            dialogs = List.copyOf(dialogs);
        }
    }
}
