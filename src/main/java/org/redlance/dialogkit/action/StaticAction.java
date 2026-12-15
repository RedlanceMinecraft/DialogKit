package org.redlance.dialogkit.action;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.event.ClickEvent;
import org.redlance.dialogkit.Checks;
import org.redlance.dialogkit.Dialog;
import org.redlance.dialogkit.DialogKey;
import org.redlance.dialogkit.Snbt;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * A click event, the same whatever the dialog's inputs hold: vanilla's {@code StaticAction}. It is written under
 * the click event's own type.
 *
 * <p>Vanilla refuses some click events a server sends, and so does this: {@code open_file} at all, an
 * {@code open_url} but to {@code http} and {@code https}, and a command with a character a command may not
 * carry. A {@code show_dialog} names a {@link Dialog} or a {@link DialogKey}, and a {@code custom} payload is
 * SNBT.</p>
 *
 * @param clickEvent the click event
 */
public record StaticAction(ClickEvent<?> clickEvent) implements Action {
    /** The schemes vanilla opens a link of: its {@code Util.ALLOWED_UNTRUSTED_LINK_PROTOCOLS}. */
    private static final Set<String> LINK_SCHEMES = Set.of("http", "https");

    /**
     * A click event, checked as vanilla checks what a server sends.
     *
     * @throws IllegalArgumentException if it is one vanilla refuses from a server
     */
    public StaticAction {
        Objects.requireNonNull(clickEvent, "clickEvent");
        ClickEvent.Action<?> action = clickEvent.action();
        if (action == ClickEvent.Action.OPEN_FILE) {
            throw new IllegalArgumentException("A server may not send open_file");
        }

        switch (clickEvent.payload()) {
            case ClickEvent.Payload.Text text when action == ClickEvent.Action.OPEN_URL -> requireLink(text.value());
            case ClickEvent.Payload.Text text when action == ClickEvent.Action.RUN_COMMAND || action == ClickEvent.Action.SUGGEST_COMMAND ->
                    Checks.chatString("command", text.value());
            case ClickEvent.Payload.Dialog dialog when !(dialog.dialog() instanceof Dialog) && !(dialog.dialog() instanceof DialogKey) ->
                    throw new IllegalArgumentException("show_dialog names a dialog or a dialog key, not " + dialog.dialog().getClass().getName());
            case ClickEvent.Payload.Custom custom when custom.nbt() != null -> Snbt.parse(custom.nbt());
            default -> {
            }
        }
    }

    private static void requireLink(String url) {
        String scheme;
        try {
            scheme = new URI(url).getScheme();
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Not a link: " + url, e);
        }
        if (scheme == null || !LINK_SCHEMES.contains(scheme.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("A link opens over http or https, not " + url);
        }
    }

    @Override
    public Key type() {
        return Key.key(Key.MINECRAFT_NAMESPACE, this.clickEvent.action().name());
    }
}
