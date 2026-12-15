package org.redlance.dialogkit.serializer;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.nbt.ByteArrayBinaryTag;
import net.kyori.adventure.nbt.ByteBinaryTag;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.nbt.DoubleBinaryTag;
import net.kyori.adventure.nbt.EndBinaryTag;
import net.kyori.adventure.nbt.FloatBinaryTag;
import net.kyori.adventure.nbt.IntArrayBinaryTag;
import net.kyori.adventure.nbt.IntBinaryTag;
import net.kyori.adventure.nbt.ListBinaryTag;
import net.kyori.adventure.nbt.LongArrayBinaryTag;
import net.kyori.adventure.nbt.LongBinaryTag;
import net.kyori.adventure.nbt.NumberBinaryTag;
import net.kyori.adventure.nbt.ShortBinaryTag;
import net.kyori.adventure.nbt.StringBinaryTag;

import java.math.BigDecimal;
import java.util.Map;

/**
 * NBT in JSON and back, converted as vanilla converts between its {@code NbtOps} and DataFixerUpper's
 * {@code JsonOps}, which is how a payload written in a dialog's JSON reaches the client as a tag.
 *
 * <p>A JSON number becomes the narrowest integer tag that holds it exactly, else a float that does, else a
 * double; a boolean becomes a byte; a list becomes a list tag, its elements' types mixed if they are. Every
 * numeric tag becomes a number, and a byte, int or long array a list of them.</p>
 */
final class NbtJson {
    private NbtJson() {
    }

    static JsonElement toJson(BinaryTag tag) {
        return switch (tag) {
            case StringBinaryTag string -> new JsonPrimitive(string.value());
            case NumberBinaryTag number -> new JsonPrimitive(number.numberValue());
            case CompoundBinaryTag compound -> {
                JsonObject object = new JsonObject();
                for (Map.Entry<String, ? extends BinaryTag> entry : compound) {
                    object.add(entry.getKey(), toJson(entry.getValue()));
                }
                yield object;
            }
            case ListBinaryTag list -> {
                JsonArray array = new JsonArray(list.size());
                for (BinaryTag element : list) {
                    array.add(toJson(element));
                }
                yield array;
            }
            // Over the arrays, not the tags: adventure-nbt's array iterators stop one element short
            case ByteArrayBinaryTag bytes -> {
                JsonArray array = new JsonArray(bytes.size());
                for (byte value : bytes.value()) {
                    array.add(value);
                }
                yield array;
            }
            case IntArrayBinaryTag ints -> {
                JsonArray array = new JsonArray(ints.size());
                for (int value : ints.value()) {
                    array.add(value);
                }
                yield array;
            }
            case LongArrayBinaryTag longs -> {
                JsonArray array = new JsonArray(longs.size());
                for (long value : longs.value()) {
                    array.add(value);
                }
                yield array;
            }
            case EndBinaryTag ignored -> throw new IllegalArgumentException("An end tag has no JSON value");
        };
    }

    static BinaryTag fromJson(JsonElement json) {
        return switch (json) {
            case JsonObject object -> {
                CompoundBinaryTag.Builder compound = CompoundBinaryTag.builder();
                for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                    compound.put(entry.getKey(), fromJson(entry.getValue()));
                }
                yield compound.build();
            }
            case JsonArray array -> {
                ListBinaryTag.Builder<BinaryTag> list = ListBinaryTag.heterogeneousListBinaryTag(array.size());
                for (JsonElement element : array) {
                    list.add(fromJson(element));
                }
                yield list.build();
            }
            case JsonPrimitive primitive when primitive.isString() -> StringBinaryTag.stringBinaryTag(primitive.getAsString());
            case JsonPrimitive primitive when primitive.isBoolean() -> ByteBinaryTag.byteBinaryTag((byte) (primitive.getAsBoolean() ? 1 : 0));
            case JsonPrimitive primitive -> number(primitive.getAsBigDecimal());
            default -> throw new JsonParseException("Not NBT: " + json);
        };
    }

    private static BinaryTag number(BigDecimal value) {
        try {
            long exact = value.longValueExact();
            if ((byte) exact == exact) {
                return ByteBinaryTag.byteBinaryTag((byte) exact);
            }
            if ((short) exact == exact) {
                return ShortBinaryTag.shortBinaryTag((short) exact);
            }
            if ((int) exact == exact) {
                return IntBinaryTag.intBinaryTag((int) exact);
            }
            return LongBinaryTag.longBinaryTag(exact);
        } catch (ArithmeticException notAnInteger) {
            double decimal = value.doubleValue();
            if ((float) decimal == decimal) {
                return FloatBinaryTag.floatBinaryTag((float) decimal);
            }
            return DoubleBinaryTag.doubleBinaryTag(decimal);
        }
    }
}
