package org.redlance.dialogkit.serializer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.json.JSONOptions;
import org.redlance.dialogkit.ActionButton;
import org.redlance.dialogkit.CommonDialogData;
import org.redlance.dialogkit.ConfirmationDialog;
import org.redlance.dialogkit.Dialog;
import org.redlance.dialogkit.DialogListDialog;
import org.redlance.dialogkit.MultiActionDialog;
import org.redlance.dialogkit.NoticeDialog;
import org.redlance.dialogkit.ServerLinksDialog;
import org.redlance.dialogkit.action.Action;
import org.redlance.dialogkit.action.CommandTemplate;
import org.redlance.dialogkit.action.CustomAll;
import org.redlance.dialogkit.body.DialogBody;
import org.redlance.dialogkit.body.ItemBody;
import org.redlance.dialogkit.body.PlainMessageBody;
import org.redlance.dialogkit.input.BooleanInput;
import org.redlance.dialogkit.input.Input;
import org.redlance.dialogkit.input.InputControl;
import org.redlance.dialogkit.input.NumberRangeInput;
import org.redlance.dialogkit.input.SingleOptionInput;
import org.redlance.dialogkit.input.TextInput;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Writes dialogs as the JSON vanilla's {@code Dialog.DIRECT_CODEC} reads, and reads them back.
 *
 * <p>Vanilla's types are registered from the start. A type of one's own, which a client registers too, is
 * registered under its key with a {@link TypeCodec} on the {@link #builder() builder}.</p>
 *
 * <p>Text is written by Adventure's own {@link GsonComponentSerializer}, by default in the format of the newest
 * client, which every client that shows dialogs reads.</p>
 */
public final class DialogSerializer {
    /** Text as the clients that show dialogs read it: the format of the newest data version Adventure knows. */
    private static final GsonComponentSerializer COMPONENTS = GsonComponentSerializer.builder()
            .options(JSONOptions.byDataVersion().at(Integer.MAX_VALUE))
            .build();
    private static final DialogSerializer DEFAULT = builder().build();

    private final Gson gson;

    private DialogSerializer(Gson gson) {
        this.gson = gson;
    }

    /**
     * The serializer of vanilla's dialogs alone.
     *
     * @return the serializer
     */
    public static DialogSerializer dialogSerializer() {
        return DEFAULT;
    }

    /**
     * Starts a serializer with vanilla's types registered.
     *
     * @return a builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Writes a dialog.
     *
     * @param dialog the dialog
     * @return its JSON
     */
    public String serialize(Dialog dialog) {
        return this.gson.toJson(dialog, Dialog.class);
    }

    /**
     * Writes a dialog as a JSON tree.
     *
     * @param dialog the dialog
     * @return its JSON
     */
    public JsonObject serializeToTree(Dialog dialog) {
        return this.gson.toJsonTree(dialog, Dialog.class).getAsJsonObject();
    }

    /**
     * Reads a dialog.
     *
     * @param json its JSON
     * @return the dialog
     * @throws JsonParseException if it is not a dialog this serializer knows, or not one a client would take
     */
    public Dialog deserialize(String json) {
        return this.deserializeFromTree(JsonParser.parseString(json));
    }

    /**
     * Reads a dialog from a JSON tree.
     *
     * @param json its JSON
     * @return the dialog
     * @throws JsonParseException if it is not a dialog this serializer knows, or not one a client would take
     */
    public Dialog deserializeFromTree(JsonElement json) {
        Dialog dialog;
        try {
            dialog = this.gson.fromJson(json, Dialog.class);
        } catch (IllegalArgumentException e) {
            // What the dialog's records refuse, as vanilla's codecs would
            throw new JsonParseException(e.getMessage(), e);
        }
        if (dialog == null) {
            throw new JsonParseException("No dialog in " + json);
        }
        return dialog;
    }

    /**
     * Builds a serializer, vanilla's types registered from the start.
     */
    public static final class Builder {
        private final Map<Key, TypeCodec<?>> dialogs = new LinkedHashMap<>();
        private final Map<Key, TypeCodec<?>> bodies = new LinkedHashMap<>();
        private final Map<Key, TypeCodec<?>> inputControls = new LinkedHashMap<>();
        private final Map<Key, TypeCodec<?>> actions = new LinkedHashMap<>();
        private GsonComponentSerializer components = COMPONENTS;

        private Builder() {
            this.dialog(NoticeDialog.TYPE, DialogCodecs.NOTICE)
                    .dialog(ConfirmationDialog.TYPE, DialogCodecs.CONFIRMATION)
                    .dialog(MultiActionDialog.TYPE, DialogCodecs.MULTI_ACTION)
                    .dialog(ServerLinksDialog.TYPE, DialogCodecs.SERVER_LINKS)
                    .dialog(DialogListDialog.TYPE, DialogCodecs.DIALOG_LIST)
                    .body(PlainMessageBody.TYPE, BodyCodecs.PLAIN_MESSAGE)
                    .body(ItemBody.TYPE, BodyCodecs.ITEM)
                    .inputControl(TextInput.TYPE, InputCodecs.TEXT)
                    .inputControl(BooleanInput.TYPE, InputCodecs.BOOLEAN)
                    .inputControl(NumberRangeInput.TYPE, InputCodecs.NUMBER_RANGE)
                    .inputControl(SingleOptionInput.TYPE, InputCodecs.SINGLE_OPTION)
                    .action(CommandTemplate.TYPE, ActionCodecs.COMMAND_TEMPLATE)
                    .action(CustomAll.TYPE, ActionCodecs.CUSTOM_ALL);

            for (ClickEvent.Action<?> action : ClickEvent.Action.NAMES.values()) {
                if (action != ClickEvent.Action.OPEN_FILE) {
                    this.action(Key.key(Key.MINECRAFT_NAMESPACE, action.name()), ActionCodecs.STATIC);
                }
            }
        }

        /**
         * Registers a type of dialog.
         *
         * @param type  the key it is written under
         * @param codec how its fields are written and read
         * @param <T>   the dialog type
         * @return this builder
         * @throws IllegalArgumentException if the key is taken
         */
        public <T extends Dialog> Builder dialog(Key type, TypeCodec<T> codec) {
            return register(this.dialogs, "dialog", type, codec);
        }

        /**
         * Registers a type of dialog body.
         *
         * @param type  the key it is written under
         * @param codec how its fields are written and read
         * @param <T>   the body type
         * @return this builder
         * @throws IllegalArgumentException if the key is taken
         */
        public <T extends DialogBody> Builder body(Key type, TypeCodec<T> codec) {
            return register(this.bodies, "dialog body", type, codec);
        }

        /**
         * Registers a type of input control.
         *
         * @param type  the key it is written under
         * @param codec how its fields are written and read
         * @param <T>   the control type
         * @return this builder
         * @throws IllegalArgumentException if the key is taken
         */
        public <T extends InputControl> Builder inputControl(Key type, TypeCodec<T> codec) {
            return register(this.inputControls, "input control", type, codec);
        }

        /**
         * Registers a type of dialog action.
         *
         * @param type  the key it is written under
         * @param codec how its fields are written and read
         * @param <T>   the action type
         * @return this builder
         * @throws IllegalArgumentException if the key is taken
         */
        public <T extends Action> Builder action(Key type, TypeCodec<T> codec) {
            return register(this.actions, "dialog action", type, codec);
        }

        /**
         * Sets how text is written and read, for clients of another version than the newest.
         *
         * @param components Adventure's serializer, set up for the clients
         * @return this builder
         */
        public Builder components(GsonComponentSerializer components) {
            this.components = Objects.requireNonNull(components, "components");
            return this;
        }

        /**
         * Builds the serializer.
         *
         * @return the serializer
         */
        public DialogSerializer build() {
            GsonBuilder gson = new GsonBuilder().disableHtmlEscaping();
            this.components.populator().apply(gson);
            gson.registerTypeHierarchyAdapter(Dialog.class, new TypeDispatch<Dialog>("dialog", this.dialogs))
                    .registerTypeHierarchyAdapter(DialogBody.class, new TypeDispatch<DialogBody>("dialog body", this.bodies))
                    .registerTypeHierarchyAdapter(InputControl.class, new TypeDispatch<InputControl>("input control", this.inputControls))
                    .registerTypeHierarchyAdapter(Action.class, new TypeDispatch<Action>("dialog action", this.actions))
                    .registerTypeAdapter(CommonDialogData.class, DialogCodecs.COMMON)
                    .registerTypeAdapter(ActionButton.class, DialogCodecs.BUTTON)
                    .registerTypeAdapter(Input.class, InputCodecs.INPUT);
            return new DialogSerializer(gson.create());
        }

        private Builder register(Map<Key, TypeCodec<?>> registry, String kind, Key type, TypeCodec<?> codec) {
            Objects.requireNonNull(codec, "codec");
            if (registry.putIfAbsent(Objects.requireNonNull(type, "type"), codec) != null) {
                throw new IllegalArgumentException("A " + kind + " of type " + type.asString() + " is already registered");
            }
            return this;
        }
    }
}
