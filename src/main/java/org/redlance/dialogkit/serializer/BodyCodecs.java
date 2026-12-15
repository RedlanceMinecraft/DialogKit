package org.redlance.dialogkit.serializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.DataComponentValue;
import net.kyori.adventure.text.serializer.gson.GsonDataComponentValue;
import org.redlance.dialogkit.body.ItemBody;
import org.redlance.dialogkit.body.ItemStackTemplate;
import org.redlance.dialogkit.body.PlainMessageBody;

import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The codecs of vanilla's dialog body types.
 */
public final class BodyCodecs {
    /** What marks a data component removed from what the item has by default, as vanilla's patches write it. */
    private static final String REMOVED_PREFIX = "!";

    /** {@code minecraft:plain_message}. */
    public static final TypeCodec<PlainMessageBody> PLAIN_MESSAGE = new TypeCodec<>() {
        @Override
        public JsonElement serialize(PlainMessageBody src, Type typeOfSrc, JsonSerializationContext context) {
            return plainMessage(src, context);
        }

        @Override
        public PlainMessageBody deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            return plainMessage(json.getAsJsonObject(), context);
        }
    };

    /** {@code minecraft:item}. */
    public static final TypeCodec<ItemBody> ITEM = new TypeCodec<>() {
        @Override
        public JsonElement serialize(ItemBody src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject object = new JsonObject();
            object.add("item", item(src.item()));
            if (src.description() != null) {
                object.add("description", plainMessage(src.description(), context));
            }
            JsonFields.bool(object, "show_decorations", src.showDecorations(), ItemBody.DEFAULT_SHOW_DECORATIONS);
            JsonFields.bool(object, "show_tooltip", src.showTooltip(), ItemBody.DEFAULT_SHOW_TOOLTIP);
            JsonFields.integer(object, "width", src.width(), ItemBody.DEFAULT_SIZE);
            JsonFields.integer(object, "height", src.height(), ItemBody.DEFAULT_SIZE);
            return object;
        }

        @Override
        public ItemBody deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject object = json.getAsJsonObject();
            JsonElement description = JsonFields.optional(object, "description");
            return new ItemBody(
                    item(JsonFields.required(object, "item")),
                    description == null ? null : description(description, context),
                    JsonFields.bool(object, "show_decorations", ItemBody.DEFAULT_SHOW_DECORATIONS),
                    JsonFields.bool(object, "show_tooltip", ItemBody.DEFAULT_SHOW_TOOLTIP),
                    JsonFields.integer(object, "width", ItemBody.DEFAULT_SIZE),
                    JsonFields.integer(object, "height", ItemBody.DEFAULT_SIZE)
            );
        }
    };

    private BodyCodecs() {
    }

    private static JsonObject plainMessage(PlainMessageBody message, JsonSerializationContext context) {
        JsonObject object = new JsonObject();
        JsonFields.component(object, "contents", message.contents(), context);
        JsonFields.integer(object, "width", message.width(), PlainMessageBody.DEFAULT_WIDTH);
        return object;
    }

    private static PlainMessageBody plainMessage(JsonObject object, JsonDeserializationContext context) {
        return new PlainMessageBody(
                JsonFields.component(object, "contents", context),
                JsonFields.integer(object, "width", PlainMessageBody.DEFAULT_WIDTH)
        );
    }

    /**
     * An item's description: vanilla's {@code PlainMessage.CODEC}, a message with its {@code contents}, or just
     * text, wrapped to the usual width.
     */
    private static PlainMessageBody description(JsonElement json, JsonDeserializationContext context) {
        if (json instanceof JsonObject object && object.has("contents")) {
            return plainMessage(object, context);
        }
        return new PlainMessageBody(context.<Component>deserialize(json, Component.class));
    }

    private static JsonObject item(ItemStackTemplate item) {
        JsonObject object = new JsonObject();
        object.addProperty("id", item.id().asString());
        JsonFields.integer(object, "count", item.count(), ItemStackTemplate.DEFAULT_COUNT);
        if (!item.components().isEmpty()) {
            JsonObject components = new JsonObject();
            for (Map.Entry<Key, DataComponentValue> entry : item.components().entrySet()) {
                if (entry.getValue() instanceof DataComponentValue.Removed) {
                    components.add(REMOVED_PREFIX + entry.getKey().asString(), new JsonObject());
                } else {
                    GsonDataComponentValue value = (GsonDataComponentValue) entry.getValue();
                    components.add(entry.getKey().asString(), value.element());
                }
            }
            object.add("components", components);
        }
        return object;
    }

    /**
     * An item: vanilla's {@code ItemStackTemplate.CODEC}, the item's id alone or an object with its count and
     * components.
     */
    private static ItemStackTemplate item(JsonElement json) {
        if (!(json instanceof JsonObject object)) {
            return new ItemStackTemplate(JsonFields.key(json, "item"));
        }

        Map<Key, DataComponentValue> components = new LinkedHashMap<>();
        JsonElement patch = JsonFields.optional(object, "components");
        if (patch != null) {
            JsonObject values = JsonFields.object(patch, "components");
            for (String name : values.keySet()) {
                JsonElement value = JsonFields.required(values, name);
                if (name.startsWith(REMOVED_PREFIX)) {
                    JsonFields.object(value, name);
                    components.put(JsonFields.key(name.substring(REMOVED_PREFIX.length()), "components"), DataComponentValue.removed());
                } else {
                    components.put(JsonFields.key(name, "components"), GsonDataComponentValue.gsonDataComponentValue(value));
                }
            }
        }

        return new ItemStackTemplate(
                JsonFields.key(object, "id"),
                JsonFields.integer(object, "count", ItemStackTemplate.DEFAULT_COUNT),
                components
        );
    }
}
