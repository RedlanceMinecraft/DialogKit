package org.redlance.dialogkit.body;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.event.DataComponentValue;
import net.kyori.adventure.text.event.DataComponentValueConverterRegistry;
import net.kyori.adventure.text.serializer.gson.GsonDataComponentValue;
import org.redlance.dialogkit.Checks;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * An item as a dialog shows it: vanilla's {@code ItemStackTemplate}.
 *
 * @param id         the item's registry key
 * @param count      how many there are, from 1 to 99
 * @param components the data components set on it, or {@link DataComponentValue#removed() removed} from what
 *                   the item has by default, converted to {@link GsonDataComponentValue} on construction
 */
public record ItemStackTemplate(Key id, int count, Map<Key, DataComponentValue> components) {
    /** The fewest items a stack may show. */
    public static final int MIN_COUNT = 1;
    /** The most items a stack may show. */
    public static final int MAX_COUNT = 99;
    /** How many there are when nothing says otherwise. */
    public static final int DEFAULT_COUNT = 1;

    /**
     * An item, checked as vanilla's codec checks it.
     *
     * @throws IllegalArgumentException if the item is air, the count is out of range or a component has no JSON value
     */
    public ItemStackTemplate {
        Objects.requireNonNull(id, "id");
        if (id.equals(Key.key("minecraft:air"))) {
            throw new IllegalArgumentException("Item must not be minecraft:air");
        }
        Checks.range("count", count, MIN_COUNT, MAX_COUNT);
        if (components.isEmpty()) {
            components = Map.of();
        } else {
            Map<Key, DataComponentValue> patch = new HashMap<>(components);
            patch.replaceAll((key, value) -> {
                if (value instanceof DataComponentValue.Removed) {
                    return value;
                }
                GsonDataComponentValue json = DataComponentValueConverterRegistry.convert(GsonDataComponentValue.class, key, value);
                if (json.element().isJsonNull()) {
                    throw new IllegalArgumentException("Missing value for component " + key);
                }
                return json;
            });
            components = Map.copyOf(patch);
        }
    }

    /**
     * One of an item, as it is by default.
     *
     * @param id the item's registry key
     */
    public ItemStackTemplate(Key id) {
        this(id, DEFAULT_COUNT, Map.of());
    }
}
