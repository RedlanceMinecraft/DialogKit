package org.redlance.dialogkit.serializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.text.event.ClickEvent;
import org.redlance.dialogkit.Snbt;
import org.redlance.dialogkit.action.CommandTemplate;
import org.redlance.dialogkit.action.CustomAll;
import org.redlance.dialogkit.action.StaticAction;

import java.lang.reflect.Type;

/**
 * The codecs of vanilla's dialog action types.
 */
public final class ActionCodecs {
    /**
     * Every click event a server may send, each registered under its own type as vanilla's {@code ActionTypes}
     * registers them: {@code minecraft:open_url}, {@code minecraft:custom} and the rest.
     */
    public static final TypeCodec<StaticAction> STATIC = new TypeCodec<>() {
        @Override
        public JsonElement serialize(StaticAction src, Type typeOfSrc, JsonSerializationContext context) {
            ClickEvent<?> event = src.clickEvent();
            JsonObject object = new JsonObject();
            switch (event.payload()) {
                case ClickEvent.Payload.Text text -> object.addProperty(textField(event.action()), text.value());
                case ClickEvent.Payload.Int page -> object.addProperty("page", page.integer());
                case ClickEvent.Payload.Dialog dialog -> object.add("dialog", DialogCodecs.dialogLike(dialog.dialog(), context));
                case ClickEvent.Payload.Custom custom -> {
                    object.addProperty("id", custom.key().asString());
                    if (custom.nbt() != null) {
                        object.add("payload", NbtJson.toJson(Snbt.parse(custom.nbt())));
                    }
                }
            }
            return object;
        }

        @Override
        public StaticAction deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject object = json.getAsJsonObject();
            Key type = JsonFields.key(object, JsonFields.TYPE);
            ClickEvent.Action<?> action = ClickEvent.Action.NAMES.value(type.value());
            if (!type.namespace().equals(Key.MINECRAFT_NAMESPACE) || action == null) {
                throw new JsonParseException("Not a click event: " + type);
            }

            ClickEvent<?> event = switch (action) {
                case ClickEvent.Action.OpenUrl ignored -> ClickEvent.openUrl(JsonFields.string(object, "url"));
                case ClickEvent.Action.RunCommand ignored -> ClickEvent.runCommand(JsonFields.string(object, "command"));
                case ClickEvent.Action.SuggestCommand ignored -> ClickEvent.suggestCommand(JsonFields.string(object, "command"));
                case ClickEvent.Action.CopyToClipboard ignored -> ClickEvent.copyToClipboard(JsonFields.string(object, "value"));
                case ClickEvent.Action.ChangePage ignored -> ClickEvent.changePage(JsonFields.integer(object, "page"));
                case ClickEvent.Action.ShowDialog ignored ->
                        ClickEvent.showDialog(DialogCodecs.dialogLike(JsonFields.required(object, "dialog"), "dialog", context));
                case ClickEvent.Action.Custom ignored -> {
                    JsonElement payload = JsonFields.optional(object, "payload");
                    yield ClickEvent.custom(JsonFields.key(object, "id"), payload == null ? null : Snbt.holder(NbtJson.fromJson(payload)));
                }
                case ClickEvent.Action.OpenFile ignored -> throw new JsonParseException("A server may not send open_file");
            };
            return new StaticAction(event);
        }

        /** Where vanilla keeps a click event's text: the url of a link, the command of a command, else the value. */
        private static String textField(ClickEvent.Action<?> action) {
            return switch (action) {
                case ClickEvent.Action.OpenUrl ignored -> "url";
                case ClickEvent.Action.RunCommand ignored -> "command";
                case ClickEvent.Action.SuggestCommand ignored -> "command";
                default -> "value";
            };
        }
    };

    /** {@code minecraft:dynamic/run_command}. */
    public static final TypeCodec<CommandTemplate> COMMAND_TEMPLATE = new TypeCodec<>() {
        @Override
        public JsonElement serialize(CommandTemplate src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject object = new JsonObject();
            object.addProperty("template", src.template());
            return object;
        }

        @Override
        public CommandTemplate deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            return new CommandTemplate(JsonFields.string(json.getAsJsonObject(), "template"));
        }
    };

    /** {@code minecraft:dynamic/custom}. */
    public static final TypeCodec<CustomAll> CUSTOM_ALL = new TypeCodec<>() {
        @Override
        public JsonElement serialize(CustomAll src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject object = new JsonObject();
            object.addProperty("id", src.id().asString());
            if (src.additions() != null) {
                object.add("additions", NbtJson.toJson(src.additions()));
            }
            return object;
        }

        @Override
        public CustomAll deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject object = json.getAsJsonObject();
            JsonElement additions = JsonFields.optional(object, "additions");
            return new CustomAll(JsonFields.key(object, "id"), additions == null ? null : compound(additions));
        }

        private static CompoundBinaryTag compound(JsonElement json) {
            BinaryTag tag = NbtJson.fromJson(json);
            if (tag instanceof CompoundBinaryTag compound) {
                return compound;
            }
            throw new JsonParseException("Field 'additions' is an object, not " + json);
        }
    };

    private ActionCodecs() {
    }
}
