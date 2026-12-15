package org.redlance.dialogkit.serializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import net.kyori.adventure.key.Key;
import org.redlance.dialogkit.Typed;

import java.lang.reflect.Type;
import java.util.Map;

/**
 * Writes and reads one of vanilla's registry-dispatched kinds by its {@code type} field: the field is written
 * first and read to choose the codec, and the codec registered under it does the rest.
 */
final class TypeDispatch<T extends Typed> implements JsonSerializer<T>, JsonDeserializer<T> {
    private final String kind;
    private final Map<Key, TypeCodec<?>> codecs;

    TypeDispatch(String kind, Map<Key, TypeCodec<?>> codecs) {
        this.kind = kind;
        this.codecs = Map.copyOf(codecs);
    }

    @Override
    public JsonElement serialize(T src, Type typeOfSrc, JsonSerializationContext context) {
        JsonElement fields = this.<T>codec(src.type()).serialize(src, src.getClass(), context);
        if (!(fields instanceof JsonObject object) || object.has(JsonFields.TYPE)) {
            throw new IllegalStateException("The codec of " + this.kind + " " + src.type().asString() + " must write its fields as an object without a type, not " + fields);
        }

        JsonObject typed = new JsonObject();
        typed.addProperty(JsonFields.TYPE, src.type().asString());
        object.entrySet().forEach(entry -> typed.add(entry.getKey(), entry.getValue()));
        return typed;
    }

    @Override
    public T deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
        JsonObject object = JsonFields.object(json, this.kind);
        return this.<T>codec(JsonFields.key(object, JsonFields.TYPE)).deserialize(object, typeOfT, context);
    }

    @SuppressWarnings("unchecked") // Each codec is registered under the type its values answer
    private <C extends T> TypeCodec<C> codec(Key type) {
        TypeCodec<?> codec = this.codecs.get(type);
        if (codec == null) {
            throw new JsonParseException("No " + this.kind + " of type " + type.asString() + " is registered");
        }
        return (TypeCodec<C>) codec;
    }
}
