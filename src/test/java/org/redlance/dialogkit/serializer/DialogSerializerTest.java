package org.redlance.dialogkit.serializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonSerializationContext;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.nbt.EndBinaryTag;
import net.kyori.adventure.nbt.ListBinaryTag;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.DataComponentValue;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.gson.GsonDataComponentValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.redlance.dialogkit.ActionButton;
import org.redlance.dialogkit.AfterAction;
import org.redlance.dialogkit.CommonDialogData;
import org.redlance.dialogkit.ConfirmationDialog;
import org.redlance.dialogkit.Dialog;
import org.redlance.dialogkit.DialogKey;
import org.redlance.dialogkit.DialogListDialog;
import org.redlance.dialogkit.DialogSet;
import org.redlance.dialogkit.MultiActionDialog;
import org.redlance.dialogkit.NoticeDialog;
import org.redlance.dialogkit.ServerLinksDialog;
import org.redlance.dialogkit.action.CommandTemplate;
import org.redlance.dialogkit.action.CustomAll;
import org.redlance.dialogkit.action.StaticAction;
import org.redlance.dialogkit.body.ItemBody;
import org.redlance.dialogkit.body.ItemStackTemplate;
import org.redlance.dialogkit.body.PlainMessageBody;
import org.redlance.dialogkit.input.BooleanInput;
import org.redlance.dialogkit.input.Input;
import org.redlance.dialogkit.input.InputControl;
import org.redlance.dialogkit.input.NumberRangeInput;
import org.redlance.dialogkit.input.SingleOptionInput;
import org.redlance.dialogkit.input.TextInput;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.translatable;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Dialogs written as vanilla's codecs read them, and read back from what vanilla writes.
 */
class DialogSerializerTest {
    private static final DialogSerializer SERIALIZER = DialogSerializer.dialogSerializer();

    @Test
    void aDialogWithNothingButItsTitleIsWrittenAsVanillaWouldWriteIt() {
        assertJson("""
                {"type": "minecraft:notice", "title": "Hello"}
                """, new NoticeDialog(new CommonDialogData(text("Hello"))));
    }

    @Test
    void everyFieldOfEveryVanillaTypeComesBackAsItWent() {
        ActionButton exit = new ActionButton(translatable("gui.back"), text("Leave", NamedTextColor.RED), 200, null);
        CommonDialogData common = CommonDialogData.builder(text("Title"))
                .externalTitle(text("Elsewhere"))
                .canCloseWithEscape(false)
                .pause(false)
                .afterAction(AfterAction.NONE)
                .body(
                        new PlainMessageBody(text("Some text"), 300),
                        new ItemBody(
                                new ItemStackTemplate(Key.key("diamond"), 3, Map.of(
                                        Key.key("custom_name"), GsonDataComponentValue.gsonDataComponentValue(JsonParser.parseString("\"Shiny\"")),
                                        Key.key("lore"), DataComponentValue.removed()
                                )),
                                new PlainMessageBody(text("A diamond"), 100), false, false, 32, 48
                        )
                )
                .inputs(
                        new Input("email", new TextInput(250, text("E-mail"), false, "a@b.c", 64, new TextInput.Multiline(3, 60))),
                        new Input("agree", new BooleanInput(text("Agree"), true, "yes", "no")),
                        new Input("level", new NumberRangeInput(150, text("Level"), "options.percent_value", 0, 10, 5f, 0.5f)),
                        new Input("color", new SingleOptionInput(180, List.of(
                                new SingleOptionInput.Entry("red", text("Red"), true),
                                new SingleOptionInput.Entry("blue")
                        ), text("Color"), false))
                )
                .build();
        NoticeDialog linked = new NoticeDialog(new CommonDialogData(text("Linked")));

        List<Dialog> dialogs = List.of(
                new NoticeDialog(common, new ActionButton(text("Go"), new StaticAction(ClickEvent.openUrl("https://example.org")))),
                new ConfirmationDialog(common,
                        new ActionButton(text("Yes"), new StaticAction(ClickEvent.runCommand("say yes"))),
                        new ActionButton(text("No"), new StaticAction(ClickEvent.suggestCommand("/say no")))),
                new MultiActionDialog(common, List.of(
                        new ActionButton(text("Copy"), new StaticAction(ClickEvent.copyToClipboard("copied"))),
                        new ActionButton(text("Page"), new StaticAction(ClickEvent.changePage(2))),
                        new ActionButton(text("Open"), new StaticAction(ClickEvent.showDialog(linked))),
                        new ActionButton(text("Held"), new StaticAction(ClickEvent.showDialog(new DialogKey(Key.key("custom_options"))))),
                        new ActionButton(text("Custom"), new StaticAction(ClickEvent.custom(Key.key("example", "custom"), BinaryTagHolder.binaryTagHolder("{a:1b,b:\"two\"}")))),
                        new ActionButton(text("Run"), new CommandTemplate("say $(email)")),
                        new ActionButton(text("Send"), new CustomAll(Key.key("example", "send"), CompoundBinaryTag.builder().putString("from", "test").build()))
                ), exit, 3),
                new ServerLinksDialog(common, exit, 1, 310),
                new DialogListDialog(common, DialogSet.tag(Key.key("pause_screen_additions")), exit, 1, 310),
                new DialogListDialog(common, DialogSet.of(linked, new DialogKey(Key.key("server_links"))), null, 2, 150)
        );

        for (Dialog dialog : dialogs) {
            assertEquals(dialog, SERIALIZER.deserialize(SERIALIZER.serialize(dialog)));
        }
    }

    @Test
    void theCompactFormsVanillaAlsoReadsAreRead() {
        Dialog dialog = SERIALIZER.deserialize("""
                {
                  "type": "dialog_list",
                  "title": {"translate": "menu.custom_options.title"},
                  "body": {"type": "item", "item": "minecraft:diamond", "description": "A diamond"},
                  "inputs": [{"type": "single_option", "key": "color", "label": "Color", "options": ["red", {"id": "blue", "initial": true}]}],
                  "dialogs": "minecraft:server_links"
                }
                """);

        DialogListDialog list = assertInstanceOf(DialogListDialog.class, dialog);
        assertEquals(new DialogSet.Direct(List.of(new DialogKey(Key.key("server_links")))), list.dialogs());

        ItemBody item = assertInstanceOf(ItemBody.class, list.common().body().getFirst());
        assertEquals(new ItemStackTemplate(Key.key("diamond")), item.item());
        assertEquals(new PlainMessageBody(text("A diamond")), item.description());

        SingleOptionInput options = assertInstanceOf(SingleOptionInput.class, list.common().inputs().getFirst().control());
        assertEquals(List.of(new SingleOptionInput.Entry("red"), new SingleOptionInput.Entry("blue", null, true)), options.entries());
    }

    /** What bungeecord-dialog could not read back. */
    @Test
    void bodiesInputsAndObjectPayloadsAreReadWhole() {
        String json = """
                {
                  "type": "minecraft:notice",
                  "title": "Hello",
                  "body": [{"type": "minecraft:plain_message", "contents": "Some text"}],
                  "inputs": [{"type": "minecraft:text", "key": "email", "label": "E-mail", "max_length": 64}],
                  "action": {"label": "Go", "action": {"type": "minecraft:custom", "id": "example:download", "payload": {"url": "https://example.org", "forced": 1}}}
                }
                """;

        assertEquals(JsonParser.parseString(json), SERIALIZER.serializeToTree(SERIALIZER.deserialize(json)));
    }

    @Test
    void aTypeOfOnesOwnIsWrittenUnderItsKey() {
        record Secret(TextInput text) implements InputControl {
            static final Key TYPE = Key.key("example", "secret");

            @Override
            public Key type() {
                return TYPE;
            }
        }

        DialogSerializer serializer = DialogSerializer.builder()
                .inputControl(Secret.TYPE, new TypeCodec<Secret>() {
                    @Override
                    public JsonElement serialize(Secret src, Type typeOfSrc, JsonSerializationContext context) {
                        return InputCodecs.TEXT.serialize(src.text(), TextInput.class, context);
                    }

                    @Override
                    public Secret deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
                        return new Secret(InputCodecs.TEXT.deserialize(json, TextInput.class, context));
                    }
                })
                .build();

        NoticeDialog dialog = new NoticeDialog(CommonDialogData.builder(text("Sign in"))
                .inputs(new Input("password", new Secret(new TextInput(text("Password")))))
                .build());
        String json = serializer.serialize(dialog);

        assertEquals(JsonParser.parseString("""
                {"type": "minecraft:notice", "title": "Sign in", "inputs": [{"type": "example:secret", "label": "Password", "key": "password"}]}
                """), JsonParser.parseString(json));
        assertEquals(dialog, serializer.deserialize(json));
        assertThrows(JsonParseException.class, () -> SERIALIZER.deserialize(json));
    }

    @Test
    void invalidPayloadsFailBeforeWritingTheDialog() {
        CompoundBinaryTag invalid = CompoundBinaryTag.builder().put("end", EndBinaryTag.endBinaryTag()).build();
        CompoundBinaryTag nested = CompoundBinaryTag.builder().put("list", ListBinaryTag.from(List.of(invalid))).build();
        assertThrows(IllegalArgumentException.class, () -> new CustomAll(Key.key("example:submit"), nested));

        DataComponentValue.TagSerializable tag = () -> BinaryTagHolder.binaryTagHolder("{}");
        assertThrows(IllegalArgumentException.class, () ->
                new ItemStackTemplate(Key.key("diamond"), 1, Map.of(Key.key("custom_data"), tag)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            """
            {"type":"notice","title":"x","body":[null]}
            """,
            """
            {"type":"notice","title":"x","inputs":[null]}
            """,
            """
            {"type":"multi_action","title":"x","actions":[null]}
            """,
            """
            {"type":"notice","title":"x","body":{"type":"item","item":"minecraft:air"}}
            """,
            """
            {"type":"notice","title":"x","body":{"type":"item","item":{"id":"air"}}}
            """,
            """
            {"type":"notice","title":"x","body":{"type":"item","item":{"id":"stone","components":{"!lore":1}}}}
            """,
            """
            {"type":"notice","title":"x","body":{"type":"item","item":{"id":"stone","components":{"lore":null}}}}
            """,
            // A dialog that pauses must unpause after a button
            """
            {"type": "minecraft:notice", "title": "x", "after_action": "none"}
            """,
            """
            {"type": "minecraft:notice", "title": "x", "action": {"label": "x", "action": {"type": "minecraft:open_file", "path": "/etc/passwd"}}}
            """,
            """
            {"type": "minecraft:notice", "title": "x", "action": {"label": "x", "action": {"type": "minecraft:open_url", "url": "ftp://example.org"}}}
            """,
            """
            {"type": "minecraft:notice", "title": "x", "action": {"label": "x", "action": {"type": "minecraft:run_command", "command": "say \\u00a7c"}}}
            """,
            """
            {"type": "minecraft:notice", "title": "x", "action": {"label": "x", "action": {"type": "minecraft:dynamic/run_command", "template": "say hi"}}}
            """,
            """
            {"type": "minecraft:notice", "title": "x", "action": {"label": "x", "width": 0}}
            """,
            """
            {"type": "minecraft:notice", "title": "x", "inputs": [{"type": "minecraft:text", "key": "e-mail", "label": "x"}]}
            """,
            """
            {"type": "minecraft:notice", "title": "x", "inputs": [{"type": "minecraft:text", "key": "e", "label": "x", "initial": "toolong", "max_length": 3}]}
            """,
            """
            {"type": "minecraft:notice", "title": "x", "inputs": [{"type": "minecraft:number_range", "key": "n", "label": "x", "start": 0, "end": 1, "initial": 2}]}
            """,
            """
            {"type": "minecraft:notice", "title": "x", "inputs": [{"type": "minecraft:single_option", "key": "o", "label": "x", "options": [{"id": "a", "initial": true}, {"id": "b", "initial": true}]}]}
            """,
            """
            {"type": "minecraft:multi_action", "title": "x", "actions": []}
            """,
            """
            {"type": "example:unknown", "title": "x"}
            """,
            """
            {"type": "minecraft:notice"}
            """,
    })
    void whatAClientWouldRefuseIsRefused(String json) {
        assertThrows(JsonParseException.class, () -> SERIALIZER.deserialize(json));
    }

    private static void assertJson(String expected, Dialog dialog) {
        assertEquals(JsonParser.parseString(expected), SERIALIZER.serializeToTree(dialog));
    }
}
