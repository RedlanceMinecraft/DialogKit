package org.redlance.dialogkit.serializer;

import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;

/**
 * How the fields of one type of dialog, body, input control or action are written and read, as Gson's own
 * serializer and deserializer pair.
 *
 * <p>Its serializer writes a JSON object of the fields alone: the {@code type} field is the
 * {@link DialogSerializer}'s, which puts it in front. Its deserializer reads the whole object, the
 * {@code type} field included. Text and everything else the serializer knows are read and written through the
 * context, as {@code context.serialize(label, Component.class)}.</p>
 *
 * @param <T> the type it writes and reads
 */
public interface TypeCodec<T> extends JsonSerializer<T>, JsonDeserializer<T> {
}
