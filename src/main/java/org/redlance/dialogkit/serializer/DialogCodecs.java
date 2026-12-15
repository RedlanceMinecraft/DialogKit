package org.redlance.dialogkit.serializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import net.kyori.adventure.dialog.DialogLike;
import org.jetbrains.annotations.Nullable;
import org.redlance.dialogkit.ActionButton;
import org.redlance.dialogkit.AfterAction;
import org.redlance.dialogkit.ButtonListDialog;
import org.redlance.dialogkit.CommonDialogData;
import org.redlance.dialogkit.ConfirmationDialog;
import org.redlance.dialogkit.Dialog;
import org.redlance.dialogkit.DialogKey;
import org.redlance.dialogkit.DialogListDialog;
import org.redlance.dialogkit.DialogSet;
import org.redlance.dialogkit.MultiActionDialog;
import org.redlance.dialogkit.NoticeDialog;
import org.redlance.dialogkit.ServerLinksDialog;
import org.redlance.dialogkit.action.Action;
import org.redlance.dialogkit.body.DialogBody;
import org.redlance.dialogkit.input.Input;

import java.lang.reflect.Type;
import java.util.List;

/**
 * The codecs of vanilla's dialog types, and of what they share.
 */
public final class DialogCodecs {
    /** The fields every dialog has, written into the dialog's own object: vanilla's {@code CommonDialogData}. */
    static final Common COMMON = new Common();
    /** A dialog's button: vanilla's {@code ActionButton}. */
    static final Button BUTTON = new Button();

    /** {@code minecraft:notice}. */
    public static final TypeCodec<NoticeDialog> NOTICE = new TypeCodec<>() {
        @Override
        public JsonElement serialize(NoticeDialog src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject object = common(src, context);
            if (!src.action().equals(NoticeDialog.DEFAULT_ACTION)) {
                object.add("action", context.serialize(src.action(), ActionButton.class));
            }
            return object;
        }

        @Override
        public NoticeDialog deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject object = json.getAsJsonObject();
            JsonElement action = JsonFields.optional(object, "action");
            return new NoticeDialog(
                    context.deserialize(object, CommonDialogData.class),
                    action == null ? NoticeDialog.DEFAULT_ACTION : context.deserialize(action, ActionButton.class)
            );
        }
    };

    /** {@code minecraft:confirmation}. */
    public static final TypeCodec<ConfirmationDialog> CONFIRMATION = new TypeCodec<>() {
        @Override
        public JsonElement serialize(ConfirmationDialog src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject object = common(src, context);
            object.add("yes", context.serialize(src.yesButton(), ActionButton.class));
            object.add("no", context.serialize(src.noButton(), ActionButton.class));
            return object;
        }

        @Override
        public ConfirmationDialog deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject object = json.getAsJsonObject();
            return new ConfirmationDialog(
                    context.deserialize(object, CommonDialogData.class),
                    context.deserialize(JsonFields.required(object, "yes"), ActionButton.class),
                    context.deserialize(JsonFields.required(object, "no"), ActionButton.class)
            );
        }
    };

    /** {@code minecraft:multi_action}. */
    public static final TypeCodec<MultiActionDialog> MULTI_ACTION = new TypeCodec<>() {
        @Override
        public JsonElement serialize(MultiActionDialog src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject object = buttonList(src, context);
            object.add("actions", JsonFields.list(src.actions(), button -> context.serialize(button, ActionButton.class)));
            return object;
        }

        @Override
        public MultiActionDialog deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject object = json.getAsJsonObject();
            return new MultiActionDialog(
                    context.deserialize(object, CommonDialogData.class),
                    JsonFields.readList(JsonFields.required(object, "actions"), "actions", action -> context.deserialize(action, ActionButton.class)),
                    exitAction(object, context),
                    columns(object)
            );
        }
    };

    /** {@code minecraft:server_links}. */
    public static final TypeCodec<ServerLinksDialog> SERVER_LINKS = new TypeCodec<>() {
        @Override
        public JsonElement serialize(ServerLinksDialog src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject object = buttonList(src, context);
            JsonFields.integer(object, "button_width", src.buttonWidth(), ActionButton.DEFAULT_WIDTH);
            return object;
        }

        @Override
        public ServerLinksDialog deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject object = json.getAsJsonObject();
            return new ServerLinksDialog(
                    context.deserialize(object, CommonDialogData.class),
                    exitAction(object, context),
                    columns(object),
                    JsonFields.integer(object, "button_width", ActionButton.DEFAULT_WIDTH)
            );
        }
    };

    /** {@code minecraft:dialog_list}. */
    public static final TypeCodec<DialogListDialog> DIALOG_LIST = new TypeCodec<>() {
        @Override
        public JsonElement serialize(DialogListDialog src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject object = buttonList(src, context);
            object.add("dialogs", switch (src.dialogs()) {
                case DialogSet.Tag tag -> new JsonPrimitive("#" + tag.tag().asString());
                case DialogSet.Direct direct -> JsonFields.list(direct.dialogs(), dialog -> dialogLike(dialog, context));
            });
            JsonFields.integer(object, "button_width", src.buttonWidth(), ActionButton.DEFAULT_WIDTH);
            return object;
        }

        @Override
        public DialogListDialog deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject object = json.getAsJsonObject();
            return new DialogListDialog(
                    context.deserialize(object, CommonDialogData.class),
                    dialogSet(JsonFields.required(object, "dialogs"), context),
                    exitAction(object, context),
                    columns(object),
                    JsonFields.integer(object, "button_width", ActionButton.DEFAULT_WIDTH)
            );
        }
    };

    private DialogCodecs() {
    }

    /**
     * A dialog named where vanilla takes a {@code Holder<Dialog>}: its key when the client holds it, the dialog
     * written out otherwise.
     */
    static JsonElement dialogLike(DialogLike dialog, JsonSerializationContext context) {
        return switch (dialog) {
            case DialogKey key -> new JsonPrimitive(key.key().asString());
            case Dialog written -> context.serialize(written, Dialog.class);
            default -> throw new IllegalArgumentException("A dialog is named by a dialog or a dialog key, not " + dialog.getClass().getName());
        };
    }

    static DialogLike dialogLike(JsonElement json, String name, JsonDeserializationContext context) {
        return json instanceof JsonObject ? context.deserialize(json, Dialog.class) : new DialogKey(JsonFields.key(json, name));
    }

    /**
     * The dialogs of a list: vanilla's {@code HolderSet<Dialog>}, a {@code #}-prefixed tag or the dialogs, one
     * alone or a list of them.
     */
    private static DialogSet dialogSet(JsonElement json, JsonDeserializationContext context) {
        if (json instanceof JsonPrimitive primitive && primitive.isString() && primitive.getAsString().startsWith("#")) {
            return DialogSet.tag(JsonFields.key(primitive.getAsString().substring(1), "dialogs"));
        }
        return new DialogSet.Direct(JsonFields.compactList(json, "dialogs", dialog -> dialogLike(dialog, "dialogs", context)));
    }

    private static JsonObject common(Dialog dialog, JsonSerializationContext context) {
        return context.serialize(dialog.common(), CommonDialogData.class).getAsJsonObject();
    }

    private static JsonObject buttonList(ButtonListDialog dialog, JsonSerializationContext context) {
        JsonObject object = common(dialog, context);
        if (dialog.exitAction() != null) {
            object.add("exit_action", context.serialize(dialog.exitAction(), ActionButton.class));
        }
        JsonFields.integer(object, "columns", dialog.columns(), ButtonListDialog.DEFAULT_COLUMNS);
        return object;
    }

    private static @Nullable ActionButton exitAction(JsonObject object, JsonDeserializationContext context) {
        JsonElement exitAction = JsonFields.optional(object, "exit_action");
        return exitAction == null ? null : context.deserialize(exitAction, ActionButton.class);
    }

    private static int columns(JsonObject object) {
        return JsonFields.integer(object, "columns", ButtonListDialog.DEFAULT_COLUMNS);
    }

    static final class Common implements JsonSerializer<CommonDialogData>, JsonDeserializer<CommonDialogData> {
        private Common() {
        }

        @Override
        public JsonElement serialize(CommonDialogData src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject object = new JsonObject();
            JsonFields.component(object, "title", src.title(), context);
            JsonFields.optionalComponent(object, "external_title", src.externalTitle(), context);
            JsonFields.bool(object, "can_close_with_escape", src.canCloseWithEscape(), CommonDialogData.DEFAULT_CAN_CLOSE_WITH_ESCAPE);
            JsonFields.bool(object, "pause", src.pause(), CommonDialogData.DEFAULT_PAUSE);
            if (src.afterAction() != CommonDialogData.DEFAULT_AFTER_ACTION) {
                object.addProperty("after_action", src.afterAction().serializedName());
            }
            if (!src.body().isEmpty()) {
                object.add("body", JsonFields.list(src.body(), body -> context.serialize(body, DialogBody.class)));
            }
            if (!src.inputs().isEmpty()) {
                object.add("inputs", JsonFields.list(src.inputs(), input -> context.serialize(input, Input.class)));
            }
            return object;
        }

        @Override
        public CommonDialogData deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject object = json.getAsJsonObject();

            AfterAction afterAction = CommonDialogData.DEFAULT_AFTER_ACTION;
            JsonElement afterActionName = JsonFields.optional(object, "after_action");
            if (afterActionName != null) {
                afterAction = AfterAction.bySerializedName(JsonFields.string(afterActionName, "after_action"));
                if (afterAction == null) {
                    throw new JsonParseException("Not an after_action: " + afterActionName);
                }
            }

            JsonElement inputs = JsonFields.optional(object, "inputs");
            return new CommonDialogData(
                    JsonFields.component(object, "title", context),
                    JsonFields.optionalComponent(object, "external_title", context),
                    JsonFields.bool(object, "can_close_with_escape", CommonDialogData.DEFAULT_CAN_CLOSE_WITH_ESCAPE),
                    JsonFields.bool(object, "pause", CommonDialogData.DEFAULT_PAUSE),
                    afterAction,
                    JsonFields.compactList(JsonFields.optional(object, "body"), "body", body -> context.deserialize(body, DialogBody.class)),
                    inputs == null ? List.of() : JsonFields.readList(inputs, "inputs", input -> context.deserialize(input, Input.class))
            );
        }
    }

    static final class Button implements JsonSerializer<ActionButton>, JsonDeserializer<ActionButton> {
        private Button() {
        }

        @Override
        public JsonElement serialize(ActionButton src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject object = new JsonObject();
            JsonFields.component(object, "label", src.label(), context);
            JsonFields.optionalComponent(object, "tooltip", src.tooltip(), context);
            JsonFields.integer(object, "width", src.width(), ActionButton.DEFAULT_WIDTH);
            if (src.action() != null) {
                object.add("action", context.serialize(src.action(), Action.class));
            }
            return object;
        }

        @Override
        public ActionButton deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject object = JsonFields.object(json, "button");
            JsonElement action = JsonFields.optional(object, "action");
            return new ActionButton(
                    JsonFields.component(object, "label", context),
                    JsonFields.optionalComponent(object, "tooltip", context),
                    JsonFields.integer(object, "width", ActionButton.DEFAULT_WIDTH),
                    action == null ? null : context.deserialize(action, Action.class)
            );
        }
    }
}
