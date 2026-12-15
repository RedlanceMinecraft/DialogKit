package org.redlance.dialogkit.serializer;

import com.google.gson.JsonParser;
import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.nbt.ByteArrayBinaryTag;
import net.kyori.adventure.nbt.ByteBinaryTag;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.nbt.DoubleBinaryTag;
import net.kyori.adventure.nbt.FloatBinaryTag;
import net.kyori.adventure.nbt.IntArrayBinaryTag;
import net.kyori.adventure.nbt.IntBinaryTag;
import net.kyori.adventure.nbt.ListBinaryTag;
import net.kyori.adventure.nbt.LongBinaryTag;
import net.kyori.adventure.nbt.ShortBinaryTag;
import net.kyori.adventure.nbt.StringBinaryTag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * NBT in JSON and back, as vanilla's {@code JsonOps} and {@code NbtOps} convert it.
 */
class NbtJsonTest {
    @Test
    void aNumberBecomesTheNarrowestTagThatHoldsItExactly() {
        assertEquals(ByteBinaryTag.byteBinaryTag((byte) 1), fromJson("1"));
        assertEquals(ShortBinaryTag.shortBinaryTag((short) 300), fromJson("300"));
        assertEquals(IntBinaryTag.intBinaryTag(70_000), fromJson("70000"));
        assertEquals(LongBinaryTag.longBinaryTag(10_000_000_000L), fromJson("10000000000"));
        assertEquals(FloatBinaryTag.floatBinaryTag(1.5f), fromJson("1.5"));
        assertEquals(DoubleBinaryTag.doubleBinaryTag(0.1), fromJson("0.1"));
        // An integral value written with a fraction is still an integer
        assertEquals(ByteBinaryTag.byteBinaryTag((byte) 2), fromJson("2.0"));
    }

    @Test
    void aBooleanBecomesAByte() {
        assertEquals(ByteBinaryTag.byteBinaryTag((byte) 1), fromJson("true"));
        assertEquals(ByteBinaryTag.byteBinaryTag((byte) 0), fromJson("false"));
    }

    @Test
    void aListBecomesAListTagMixedOrNot() {
        ListBinaryTag same = assertInstanceOf(ListBinaryTag.class, fromJson("[\"a\", \"b\"]"));
        assertEquals(StringBinaryTag.stringBinaryTag("b"), same.get(1));

        ListBinaryTag mixed = assertInstanceOf(ListBinaryTag.class, fromJson("[\"a\", 1, {\"b\": 2}]"));
        assertEquals(StringBinaryTag.stringBinaryTag("a"), mixed.get(0));
        assertEquals(ByteBinaryTag.byteBinaryTag((byte) 1), mixed.get(1));
        assertEquals(CompoundBinaryTag.builder().putByte("b", (byte) 2).build(), mixed.get(2));
    }

    @Test
    void everyTagBecomesJsonAndArraysBecomeListsOfNumbers() {
        CompoundBinaryTag tag = CompoundBinaryTag.builder()
                .putString("text", "hi")
                .putInt("int", 5)
                .putDouble("double", 2.5)
                .put("bytes", ByteArrayBinaryTag.byteArrayBinaryTag((byte) 1, (byte) 2))
                .put("ints", IntArrayBinaryTag.intArrayBinaryTag(3, 4))
                .put("list", ListBinaryTag.from(List.of(StringBinaryTag.stringBinaryTag("x"))))
                .build();

        assertEquals(JsonParser.parseString("""
                {"text": "hi", "int": 5, "double": 2.5, "bytes": [1, 2], "ints": [3, 4], "list": ["x"]}
                """), NbtJson.toJson(tag));
    }

    private static BinaryTag fromJson(String json) {
        return NbtJson.fromJson(JsonParser.parseString(json));
    }
}
