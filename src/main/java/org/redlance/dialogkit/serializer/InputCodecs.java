package org.redlance.dialogkit.serializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import org.jetbrains.annotations.Nullable;
import org.redlance.dialogkit.input.BooleanInput;
import org.redlance.dialogkit.input.Input;
import org.redlance.dialogkit.input.InputControl;
import org.redlance.dialogkit.input.NumberRangeInput;
import org.redlance.dialogkit.input.SingleOptionInput;
import org.redlance.dialogkit.input.TextInput;

import java.lang.reflect.Type;

/**
 * The codecs of vanilla's input control types, and of the input that holds one.
 */
public final class InputCodecs {
    /** An input: its key beside its control's fields, in one object, as vanilla's {@code Input} writes it. */
    static final InputAdapter INPUT = new InputAdapter();

    /** {@code minecraft:text}. */
    public static final TypeCodec<TextInput> TEXT = new TypeCodec<>() {
        @Override
        public JsonElement serialize(TextInput src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject object = new JsonObject();
            JsonFields.integer(object, "width", src.width(), InputControl.DEFAULT_WIDTH);
            JsonFields.component(object, "label", src.label(), context);
            JsonFields.bool(object, "label_visible", src.labelVisible(), TextInput.DEFAULT_LABEL_VISIBLE);
            JsonFields.string(object, "initial", src.initial(), TextInput.DEFAULT_INITIAL);
            JsonFields.integer(object, "max_length", src.maxLength(), TextInput.DEFAULT_MAX_LENGTH);
            if (src.multiline() != null) {
                JsonObject multiline = new JsonObject();
                if (src.multiline().maxLines() != null) {
                    multiline.addProperty("max_lines", src.multiline().maxLines());
                }
                if (src.multiline().height() != null) {
                    multiline.addProperty("height", src.multiline().height());
                }
                object.add("multiline", multiline);
            }
            return object;
        }

        @Override
        public TextInput deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject object = json.getAsJsonObject();
            return new TextInput(
                    JsonFields.integer(object, "width", InputControl.DEFAULT_WIDTH),
                    JsonFields.component(object, "label", context),
                    JsonFields.bool(object, "label_visible", TextInput.DEFAULT_LABEL_VISIBLE),
                    JsonFields.string(object, "initial", TextInput.DEFAULT_INITIAL),
                    JsonFields.integer(object, "max_length", TextInput.DEFAULT_MAX_LENGTH),
                    multiline(JsonFields.optional(object, "multiline"))
            );
        }

        private static TextInput.@Nullable Multiline multiline(@Nullable JsonElement json) {
            if (json == null) {
                return null;
            }
            JsonObject object = JsonFields.object(json, "multiline");
            return new TextInput.Multiline(JsonFields.optionalInteger(object, "max_lines"), JsonFields.optionalInteger(object, "height"));
        }
    };

    /** {@code minecraft:boolean}. */
    public static final TypeCodec<BooleanInput> BOOLEAN = new TypeCodec<>() {
        @Override
        public JsonElement serialize(BooleanInput src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject object = new JsonObject();
            JsonFields.component(object, "label", src.label(), context);
            JsonFields.bool(object, "initial", src.initial(), BooleanInput.DEFAULT_INITIAL);
            JsonFields.string(object, "on_true", src.onTrue(), BooleanInput.DEFAULT_ON_TRUE);
            JsonFields.string(object, "on_false", src.onFalse(), BooleanInput.DEFAULT_ON_FALSE);
            return object;
        }

        @Override
        public BooleanInput deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject object = json.getAsJsonObject();
            return new BooleanInput(
                    JsonFields.component(object, "label", context),
                    JsonFields.bool(object, "initial", BooleanInput.DEFAULT_INITIAL),
                    JsonFields.string(object, "on_true", BooleanInput.DEFAULT_ON_TRUE),
                    JsonFields.string(object, "on_false", BooleanInput.DEFAULT_ON_FALSE)
            );
        }
    };

    /** {@code minecraft:number_range}. */
    public static final TypeCodec<NumberRangeInput> NUMBER_RANGE = new TypeCodec<>() {
        @Override
        public JsonElement serialize(NumberRangeInput src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject object = new JsonObject();
            JsonFields.integer(object, "width", src.width(), InputControl.DEFAULT_WIDTH);
            JsonFields.component(object, "label", src.label(), context);
            JsonFields.string(object, "label_format", src.labelFormat(), NumberRangeInput.DEFAULT_LABEL_FORMAT);
            object.addProperty("start", src.start());
            object.addProperty("end", src.end());
            if (src.initial() != null) {
                object.addProperty("initial", src.initial());
            }
            if (src.step() != null) {
                object.addProperty("step", src.step());
            }
            return object;
        }

        @Override
        public NumberRangeInput deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject object = json.getAsJsonObject();
            return new NumberRangeInput(
                    JsonFields.integer(object, "width", InputControl.DEFAULT_WIDTH),
                    JsonFields.component(object, "label", context),
                    JsonFields.string(object, "label_format", NumberRangeInput.DEFAULT_LABEL_FORMAT),
                    JsonFields.decimal(object, "start"),
                    JsonFields.decimal(object, "end"),
                    JsonFields.optionalDecimal(object, "initial"),
                    JsonFields.optionalDecimal(object, "step")
            );
        }
    };

    /** {@code minecraft:single_option}. */
    public static final TypeCodec<SingleOptionInput> SINGLE_OPTION = new TypeCodec<>() {
        @Override
        public JsonElement serialize(SingleOptionInput src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject object = new JsonObject();
            JsonFields.integer(object, "width", src.width(), InputControl.DEFAULT_WIDTH);
            object.add("options", JsonFields.list(src.entries(), entry -> {
                JsonObject option = new JsonObject();
                option.addProperty("id", entry.id());
                JsonFields.optionalComponent(option, "display", entry.display(), context);
                JsonFields.bool(option, "initial", entry.initial(), SingleOptionInput.Entry.DEFAULT_INITIAL);
                return option;
            }));
            JsonFields.component(object, "label", src.label(), context);
            JsonFields.bool(object, "label_visible", src.labelVisible(), SingleOptionInput.DEFAULT_LABEL_VISIBLE);
            return object;
        }

        @Override
        public SingleOptionInput deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject object = json.getAsJsonObject();
            return new SingleOptionInput(
                    JsonFields.integer(object, "width", InputControl.DEFAULT_WIDTH),
                    JsonFields.readList(JsonFields.required(object, "options"), "options", option -> entry(option, context)),
                    JsonFields.component(object, "label", context),
                    JsonFields.bool(object, "label_visible", SingleOptionInput.DEFAULT_LABEL_VISIBLE)
            );
        }

        /** An option: vanilla's {@code Entry.CODEC}, an object or its id alone. */
        private static SingleOptionInput.Entry entry(JsonElement json, JsonDeserializationContext context) {
            if (json instanceof JsonPrimitive) {
                return new SingleOptionInput.Entry(JsonFields.string(json, "options"));
            }
            JsonObject object = JsonFields.object(json, "options");
            return new SingleOptionInput.Entry(
                    JsonFields.string(object, "id"),
                    JsonFields.optionalComponent(object, "display", context),
                    JsonFields.bool(object, "initial", SingleOptionInput.Entry.DEFAULT_INITIAL)
            );
        }
    };

    private InputCodecs() {
    }

    static final class InputAdapter implements JsonSerializer<Input>, JsonDeserializer<Input> {
        private InputAdapter() {
        }

        @Override
        public JsonElement serialize(Input src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject object = context.serialize(src.control(), InputControl.class).getAsJsonObject();
            object.addProperty("key", src.key());
            return object;
        }

        @Override
        public Input deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject object = JsonFields.object(json, "input");
            return new Input(JsonFields.string(object, "key"), context.deserialize(object, InputControl.class));
        }
    }
}
