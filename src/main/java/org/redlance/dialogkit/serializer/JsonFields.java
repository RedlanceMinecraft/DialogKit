package org.redlance.dialogkit.serializer;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Fields read as vanilla's codecs read them, and written as its {@code optionalFieldOf} writes them: a field
 * holding its default is left out. A field that is there but {@code null} is taken for one that is not.
 */
final class JsonFields {
    static final String TYPE = "type";

    private JsonFields() {
    }

    static JsonElement required(JsonObject object, String name) {
        JsonElement element = optional(object, name);
        if (element == null) {
            throw new JsonParseException("Missing field '" + name + "'");
        }
        return element;
    }

    static @Nullable JsonElement optional(JsonObject object, String name) {
        JsonElement element = object.get(name);
        return element == null || element.isJsonNull() ? null : element;
    }

    static Component component(JsonObject object, String name, JsonDeserializationContext context) {
        return context.deserialize(required(object, name), Component.class);
    }

    static @Nullable Component optionalComponent(JsonObject object, String name, JsonDeserializationContext context) {
        JsonElement element = optional(object, name);
        return element == null ? null : context.deserialize(element, Component.class);
    }

    static String string(JsonObject object, String name) {
        return string(required(object, name), name);
    }

    static String string(JsonObject object, String name, String fallback) {
        JsonElement element = optional(object, name);
        return element == null ? fallback : string(element, name);
    }

    static String string(JsonElement element, String name) {
        if (element instanceof JsonPrimitive primitive && primitive.isString()) {
            return primitive.getAsString();
        }
        throw new JsonParseException("Field '" + name + "' is a string, not " + element);
    }

    static Key key(JsonObject object, String name) {
        return key(required(object, name), name);
    }

    static Key key(JsonElement element, String name) {
        return key(string(element, name), name);
    }

    static Key key(String value, String name) {
        try {
            return Key.key(value);
        } catch (InvalidKeyException e) {
            throw new JsonParseException("Field '" + name + "' is not a key: " + value, e);
        }
    }

    static int integer(JsonObject object, String name) {
        return number(required(object, name), name).intValue();
    }

    static int integer(JsonObject object, String name, int fallback) {
        Integer value = optionalInteger(object, name);
        return value == null ? fallback : value;
    }

    static @Nullable Integer optionalInteger(JsonObject object, String name) {
        JsonElement element = optional(object, name);
        return element == null ? null : number(element, name).intValue();
    }

    static float decimal(JsonObject object, String name) {
        return number(required(object, name), name).floatValue();
    }

    static @Nullable Float optionalDecimal(JsonObject object, String name) {
        JsonElement element = optional(object, name);
        return element == null ? null : number(element, name).floatValue();
    }

    static boolean bool(JsonObject object, String name, boolean fallback) {
        JsonElement element = optional(object, name);
        if (element == null) {
            return fallback;
        }
        if (element instanceof JsonPrimitive primitive && primitive.isBoolean()) {
            return primitive.getAsBoolean();
        }
        throw new JsonParseException("Field '" + name + "' is a boolean, not " + element);
    }

    static JsonObject object(JsonElement element, String name) {
        if (element instanceof JsonObject object) {
            return object;
        }
        throw new JsonParseException("Field '" + name + "' is an object, not " + element);
    }

    static <T> List<T> readList(JsonElement element, String name, Function<JsonElement, T> reader) {
        if (!(element instanceof JsonArray array)) {
            throw new JsonParseException("Expected a list in '" + name + "'");
        }
        List<T> list = new ArrayList<>(array.size());
        for (JsonElement entry : array) {
            if (entry.isJsonNull()) {
                throw new JsonParseException("Null element in '" + name + "'");
            }
            list.add(reader.apply(entry));
        }
        return list;
    }

    /**
     * A list vanilla's {@code ExtraCodecs.compactListCodec} reads: a list, or its only element alone.
     */
    static <T> List<T> compactList(@Nullable JsonElement element, String name, Function<JsonElement, T> reader) {
        if (element == null) {
            return List.of();
        }
        return element.isJsonArray() ? readList(element, name, reader) : List.of(reader.apply(element));
    }

    private static Number number(JsonElement element, String name) {
        if (element instanceof JsonPrimitive primitive && primitive.isNumber()) {
            return primitive.getAsNumber();
        }
        throw new JsonParseException("Field '" + name + "' is a number, not " + element);
    }

    static void component(JsonObject object, String name, Component component, JsonSerializationContext context) {
        object.add(name, context.serialize(component, Component.class));
    }

    static void optionalComponent(JsonObject object, String name, @Nullable Component component, JsonSerializationContext context) {
        if (component != null) {
            component(object, name, component, context);
        }
    }

    static void integer(JsonObject object, String name, int value, int fallback) {
        if (value != fallback) {
            object.addProperty(name, value);
        }
    }

    static void bool(JsonObject object, String name, boolean value, boolean fallback) {
        if (value != fallback) {
            object.addProperty(name, value);
        }
    }

    static void string(JsonObject object, String name, String value, String fallback) {
        if (!value.equals(fallback)) {
            object.addProperty(name, value);
        }
    }

    static <T> JsonArray list(List<T> values, Function<T, JsonElement> writer) {
        JsonArray array = new JsonArray(values.size());
        for (T value : values) {
            array.add(writer.apply(value));
        }
        return array;
    }
}
